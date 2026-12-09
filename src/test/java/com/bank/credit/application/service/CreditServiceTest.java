package com.bank.credit.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.credit.application.exception.CreditNotFoundException;
import com.bank.credit.application.exception.CreditRuleViolationException;
import com.bank.credit.application.port.out.CreditEventPublisherPort;
import com.bank.credit.application.port.out.CreditPersistencePort;
import com.bank.credit.application.port.out.CustomerLookupPort;
import com.bank.credit.domain.Credit;
import com.bank.credit.domain.CreditOpening;
import com.bank.credit.domain.CreditStatus;
import com.bank.credit.domain.CreditType;
import com.bank.credit.domain.CustomerProfile;
import com.bank.credit.domain.CustomerType;
import com.bank.credit.domain.DebtEventStatus;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Verifies credit customer rules, overdue blocking and lifecycle events.
 */
@ExtendWith(MockitoExtension.class)
class CreditServiceTest {

	@Mock
	private CreditPersistencePort persistencePort;

	@Mock
	private CustomerLookupPort customerLookupPort;

	@Mock
	private CreditEventPublisherPort eventPublisherPort;

	@InjectMocks
	private CreditService creditService;

	/**
	 * Creates a personal credit when the customer has no prior personal credit.
	 */
	@Test
	void createAllowsOnePersonalCredit() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.PERSONAL)));
		when(persistencePort.existsByCustomerIdAndStatus("customer-1", CreditStatus.OVERDUE))
				.thenReturn(Single.just(false));
		when(persistencePort.existsByCustomerIdAndCreditType("customer-1", CreditType.PERSONAL))
				.thenReturn(Single.just(false));
		when(persistencePort.save(any(Credit.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		creditService.create(personalOpening()).test()
				.assertValue(credit -> credit.creditType() == CreditType.PERSONAL
						&& credit.availableBalance().equals(new BigDecimal("5000")))
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Rejects a second personal credit for the same personal customer.
	 */
	@Test
	void createRejectsDuplicatePersonalCredit() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.PERSONAL)));
		when(persistencePort.existsByCustomerIdAndStatus("customer-1", CreditStatus.OVERDUE))
				.thenReturn(Single.just(false));
		when(persistencePort.existsByCustomerIdAndCreditType("customer-1", CreditType.PERSONAL))
				.thenReturn(Single.just(true));

		creditService.create(personalOpening()).test()
				.assertError(CreditRuleViolationException.class);
		verify(persistencePort, never()).save(any(Credit.class));
	}

	/**
	 * Rejects any new product when the customer already has overdue debt.
	 */
	@Test
	void createRejectsCustomerWithOverdueDebt() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.PERSONAL)));
		when(persistencePort.existsByCustomerIdAndStatus("customer-1", CreditStatus.OVERDUE))
				.thenReturn(Single.just(true));

		creditService.create(personalOpening()).test()
				.assertError(CreditRuleViolationException.class);
		verify(persistencePort, never()).save(any(Credit.class));
	}

	/**
	 * Allows multiple business credits without checking the personal-credit limit.
	 */
	@Test
	void createAllowsBusinessCreditsForBusinessCustomer() {
		CreditOpening opening = new CreditOpening(
				"customer-1", CreditType.BUSINESS, new BigDecimal("10000"), null, null, null);
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.BUSINESS)));
		when(persistencePort.existsByCustomerIdAndStatus("customer-1", CreditStatus.OVERDUE))
				.thenReturn(Single.just(false));
		when(persistencePort.save(any(Credit.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		creditService.create(opening).test()
				.assertValue(credit -> credit.creditType() == CreditType.BUSINESS)
				.assertComplete()
				.assertNoErrors();
		verify(persistencePort, never())
				.existsByCustomerIdAndCreditType("customer-1", CreditType.BUSINESS);
	}

	/**
	 * Allows credit cards for personal customers without counting them as personal credits.
	 */
	@Test
	void createAllowsCreditCardForPersonalCustomer() {
		CreditOpening opening = new CreditOpening(
				"customer-1",
				CreditType.CREDIT_CARD,
				new BigDecimal("5000"),
				null,
				null,
				"4557-8800-1234-5678");
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.PERSONAL)));
		when(persistencePort.existsByCustomerIdAndStatus("customer-1", CreditStatus.OVERDUE))
				.thenReturn(Single.just(false));
		when(persistencePort.save(any(Credit.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		creditService.create(opening).test()
				.assertValue(credit -> credit.creditType() == CreditType.CREDIT_CARD)
				.assertComplete()
				.assertNoErrors();
		verify(persistencePort, never())
				.existsByCustomerIdAndCreditType("customer-1", CreditType.CREDIT_CARD);
	}

	/**
	 * Rejects a personal credit requested by a business customer.
	 */
	@Test
	void createRejectsPersonalCreditForBusinessCustomer() {
		when(customerLookupPort.findById("customer-1"))
				.thenReturn(Single.just(new CustomerProfile("customer-1", CustomerType.BUSINESS)));

		creditService.create(personalOpening()).test()
				.assertError(CreditRuleViolationException.class);
		verify(persistencePort, never()).save(any(Credit.class));
	}

	/**
	 * Signals a not-found error when the requested credit does not exist.
	 */
	@Test
	void findByIdSignalsNotFound() {
		when(persistencePort.findById("missing")).thenReturn(Maybe.empty());

		creditService.findById("missing").test()
				.assertError(CreditNotFoundException.class);
	}

	/**
	 * Publishes DETECTED when reconciliation finds a past-due product.
	 */
	@Test
	void reconcilePublishesDetectedTransition() {
		Credit overdue = new Credit("credit-1", "customer-1", CreditType.PERSONAL,
				new BigDecimal("5000"), new BigDecimal("4500"), new BigDecimal("500"), null,
				LocalDate.now().minusDays(1), CreditStatus.ACTIVE);
		when(persistencePort.findAll()).thenReturn(Flowable.just(overdue));
		when(persistencePort.save(any(Credit.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		creditService.reconcileOverdueDebts().test()
				.assertComplete();

		verify(eventPublisherPort).publishOverdueDebt(
				any(Credit.class), eq(DebtEventStatus.DETECTED), anyString());
	}

	/**
	 * Publishes CLEARED when reconciliation finds that the debt is no longer overdue.
	 */
	@Test
	void reconcilePublishesClearedTransition() {
		Credit cleared = new Credit("credit-1", "customer-1", CreditType.PERSONAL,
				new BigDecimal("5000"), new BigDecimal("5000"), BigDecimal.ZERO, null,
				LocalDate.now().minusDays(1), CreditStatus.OVERDUE);
		when(persistencePort.findAll()).thenReturn(Flowable.just(cleared));
		when(persistencePort.save(any(Credit.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		creditService.reconcileOverdueDebts().test()
				.assertComplete();

		verify(eventPublisherPort).publishOverdueDebt(
				any(Credit.class), eq(DebtEventStatus.CLEARED), anyString());
	}

	/**
	 * Supplies a personal credit opening request for service tests.
	 *
	 * @return valid personal credit data
	 */
	private CreditOpening personalOpening() {
		return new CreditOpening("customer-1", CreditType.PERSONAL, new BigDecimal("5000"), null, null, null);
	}
}
