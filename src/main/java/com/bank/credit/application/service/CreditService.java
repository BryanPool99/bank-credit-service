package com.bank.credit.application.service;

import com.bank.credit.application.exception.CreditNotFoundException;
import com.bank.credit.application.exception.CreditRuleViolationException;
import com.bank.credit.application.exception.CustomerServiceUnavailableException;
import com.bank.credit.application.port.in.CreditUseCase;
import com.bank.credit.application.port.out.CreditEventPublisherPort;
import com.bank.credit.application.port.out.CreditPersistencePort;
import com.bank.credit.application.port.out.CustomerLookupPort;
import com.bank.credit.domain.Credit;
import com.bank.credit.domain.CreditOpening;
import com.bank.credit.domain.CreditStatus;
import com.bank.credit.domain.CreditType;
import com.bank.credit.domain.CreditUpdate;
import com.bank.credit.domain.CustomerProfile;
import com.bank.credit.domain.CustomerType;
import com.bank.credit.domain.DebtEventStatus;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.time.LocalDate;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implements credit use cases through customer, persistence and event ports.
 */
@Service
public class CreditService implements CreditUseCase {

	private static final Logger log = LoggerFactory.getLogger(CreditService.class);

	private static final String DETECTED_REASON = "Outstanding debt is past its due date";

	private static final String CLEARED_REASON = "Credit debt is no longer overdue";

	private final CreditPersistencePort persistencePort;

	private final CustomerLookupPort customerLookupPort;

	private final CreditEventPublisherPort eventPublisherPort;

	/**
	 * Creates the application service with its output ports.
	 *
	 * @param persistencePort credit storage port
	 * @param customerLookupPort customer lookup port
	 * @param eventPublisherPort credit event publisher port
	 */
	public CreditService(
			CreditPersistencePort persistencePort,
			CustomerLookupPort customerLookupPort,
			CreditEventPublisherPort eventPublisherPort) {
		this.persistencePort = persistencePort;
		this.customerLookupPort = customerLookupPort;
		this.eventPublisherPort = eventPublisherPort;
	}

	/**
	 * Validates customer and product rules before persisting a credit product.
	 *
	 * @param opening requested credit data
	 * @return the persisted credit product
	 */
	@Override
	public Single<Credit> create(CreditOpening opening) {
		if (opening == null
				|| opening.customerId() == null
				|| opening.customerId().isBlank()
				|| opening.creditType() == null
				|| opening.creditLimit() == null) {
			return Single.error(new CreditRuleViolationException(
					"Customer identifier, credit type, and credit limit are required"));
		}
		return customerLookupPort.findById(opening.customerId())
				.flatMap(customer -> createForCustomer(opening, customer))
				.doOnSuccess(credit -> log.info("Created credit id={} type={}", credit.id(), credit.creditType()));
	}

	/**
	 * Streams all credit products.
	 *
	 * @return all persisted products
	 */
	@Override
	public Flowable<Credit> findAll() {
		return persistencePort.findAll()
				.doOnComplete(() -> log.debug("Completed credit listing"));
	}

	/**
	 * Retrieves a credit product or signals that it does not exist.
	 *
	 * @param id credit identifier
	 * @return the requested product
	 */
	@Override
	public Single<Credit> findById(String id) {
		return persistencePort.findById(id)
				.switchIfEmpty(Maybe.error(new CreditNotFoundException(id)))
				.toSingle()
				.doOnSuccess(credit -> log.debug("Found credit id={}", credit.id()));
	}

	/**
	 * Streams all products associated with a customer.
	 *
	 * @param customerId customer identifier
	 * @return the customer's credit products
	 */
	@Override
	public Flowable<Credit> findByCustomerId(String customerId) {
		return persistencePort.findByCustomerId(customerId);
	}

	/**
	 * Applies credit changes while preserving product type and ownership.
	 *
	 * @param id credit identifier
	 * @param update requested credit changes
	 * @return the persisted updated product
	 */
	@Override
	public Single<Credit> update(String id, CreditUpdate update) {
		LocalDate today = LocalDate.now();
		return findById(id)
				.map(credit -> credit.apply(update))
				.flatMap(credit -> {
					Credit reconciled = credit.reconciled(today);
					return persistencePort.save(reconciled)
							.doOnSuccess(saved -> publishTransition(credit, saved));
				})
				.doOnSuccess(credit -> log.info("Updated credit id={} status={}", credit.id(), credit.status()));
	}

	/**
	 * Deletes a credit product after verifying that it exists.
	 *
	 * @param id credit identifier
	 * @return completion signal for deletion
	 */
	@Override
	public Completable delete(String id) {
		return findById(id)
				.flatMapCompletable(credit -> persistencePort.deleteById(credit.id()))
				.doOnComplete(() -> log.info("Deleted credit id={}", id));
	}

	/**
	 * Reconciles every product against the current date and publishes status changes.
	 *
	 * @return completion signal
	 */
	@Override
	public Completable reconcileOverdueDebts() {
		LocalDate today = LocalDate.now();
		return persistencePort.findAll()
				.flatMapSingle(credit -> reconcile(credit, today))
				.ignoreElements()
				.doOnComplete(() -> log.debug("Completed overdue debt reconciliation"));
	}

	/**
	 * Persists a status transition for one credit product, if required.
	 *
	 * @param credit persisted credit product
	 * @param today current date
	 * @return the possibly updated product
	 */
	private Single<Credit> reconcile(Credit credit, LocalDate today) {
		Credit reconciled = credit.reconciled(today);
		if (reconciled.status() == credit.status()) {
			return Single.just(credit);
		}
		return persistencePort.save(reconciled)
				.doOnSuccess(saved -> publishTransition(credit, saved));
	}

	/**
	 * Publishes a transition only when the lifecycle status actually changed.
	 *
	 * @param previous credit state before persistence
	 * @param saved persisted credit state
	 */
	private void publishTransition(Credit previous, Credit saved) {
		if (saved.status() == previous.status()) {
			return;
		}
		if (saved.status() == CreditStatus.OVERDUE) {
			eventPublisherPort.publishOverdueDebt(saved, DebtEventStatus.DETECTED, DETECTED_REASON);
			log.info("Published overdue debt DETECTED for credit id={}", saved.id());
		} else {
			eventPublisherPort.publishOverdueDebt(saved, DebtEventStatus.CLEARED, CLEARED_REASON);
			log.info("Published overdue debt CLEARED for credit id={}", saved.id());
		}
	}

	/**
	 * Applies customer-specific credit rules and enforces the personal-credit limit.
	 *
	 * @param opening requested credit data
	 * @param customer validated customer profile
	 * @return persisted credit product or a business-rule error
	 */
	private Single<Credit> createForCustomer(CreditOpening opening, CustomerProfile customer) {
		if (customer.customerType() == null) {
			return Single.error(new CustomerServiceUnavailableException(
					"Customer service returned an unknown customer type"));
		}
		if (!opening.customerId().equals(customer.id())) {
			return Single.error(new CustomerServiceUnavailableException(
					"Customer service returned a different customer identifier"));
		}
		if (opening.creditType() == CreditType.PERSONAL && customer.customerType() != CustomerType.PERSONAL) {
			return Single.error(new CreditRuleViolationException(
					"Personal credit products require a personal customer"));
		}
		if (opening.creditType() == CreditType.BUSINESS && customer.customerType() != CustomerType.BUSINESS) {
			return Single.error(new CreditRuleViolationException(
					"Business credit products require a business customer"));
		}
		return persistencePort.existsByCustomerIdAndStatus(customer.id(), CreditStatus.OVERDUE)
				.flatMap(hasOverdue -> hasOverdue
						? Single.error(new CreditRuleViolationException(
								"Customer has overdue debt and cannot open new credit products"))
						: openCredit(opening, customer));
	}

	/**
	 * Opens and persists a credit product after the customer rules have passed.
	 *
	 * @param opening requested credit data
	 * @param customer validated customer profile
	 * @return persisted credit product
	 */
	private Single<Credit> openCredit(CreditOpening opening, CustomerProfile customer) {
		Credit credit;
		try {
			credit = Credit.open(opening, UUID.randomUUID().toString().replace("-", ""));
		} catch (IllegalArgumentException exception) {
			return Single.error(new CreditRuleViolationException(exception.getMessage()));
		}

		Single<Credit> saved;
		if (customer.customerType() == CustomerType.PERSONAL && credit.creditType() == CreditType.PERSONAL) {
			saved = persistencePort.existsByCustomerIdAndCreditType(customer.id(), CreditType.PERSONAL)
					.flatMap(exists -> exists
							? Single.error(new CreditRuleViolationException(
									"Personal customers may have only one personal credit"))
							: persistencePort.save(credit));
		} else {
			saved = persistencePort.save(credit);
		}
		return saved.doOnSuccess(persisted -> {
			if (persisted.status() == CreditStatus.OVERDUE) {
				eventPublisherPort.publishOverdueDebt(persisted, DebtEventStatus.DETECTED, DETECTED_REASON);
			}
		});
	}
}
