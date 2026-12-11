package com.bank.credit.infrastructure.persistence.mongo;

import com.bank.credit.application.port.out.CreditPersistencePort;
import com.bank.credit.domain.Credit;
import com.bank.credit.domain.CreditStatus;
import com.bank.credit.domain.CreditType;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Implements credit persistence operations with reactive MongoDB.
 */
@Repository
@RequiredArgsConstructor
public class CreditPersistenceAdapter implements CreditPersistencePort {

	private final CreditMongoRepository repository;

	private final CreditDocumentMapper mapper;

	/**
	 * Stores a credit product and maps it back to the domain.
	 *
	 * @param credit credit to persist
	 * @return persisted credit
	 */
	@Override
	public Single<Credit> save(Credit credit) {
		return Single.fromPublisher(repository.save(mapper.toDocument(credit)).map(mapper::toDomain));
	}

	/**
	 * Streams all stored credit products.
	 *
	 * @return stream of credits
	 */
	@Override
	public Flowable<Credit> findAll() {
		return Flowable.fromPublisher(repository.findAll().map(mapper::toDomain));
	}

	/**
	 * Finds a product by identifier.
	 *
	 * @param id credit identifier
	 * @return matching credit or empty
	 */
	@Override
	public Maybe<Credit> findById(String id) {
		return Maybe.fromPublisher(repository.findById(id).map(mapper::toDomain));
	}

	/**
	 * Streams products owned by one customer.
	 *
	 * @param customerId customer identifier
	 * @return matching credit products
	 */
	@Override
	public Flowable<Credit> findByCustomerId(String customerId) {
		return Flowable.fromPublisher(repository.findByCustomerId(customerId).map(mapper::toDomain));
	}

	/**
	 * Checks whether the customer has a product of a particular type.
	 *
	 * @param customerId customer identifier
	 * @param creditType product classification
	 * @return whether a matching credit exists
	 */
	@Override
	public Single<Boolean> existsByCustomerIdAndCreditType(String customerId, CreditType creditType) {
		return Single.fromPublisher(repository.existsByCustomerIdAndCreditType(customerId, creditType));
	}

	/**
	 * Checks whether the customer has a product with a particular status.
	 *
	 * @param customerId customer identifier
	 * @param status lifecycle status
	 * @return whether a matching credit exists
	 */
	@Override
	public Single<Boolean> existsByCustomerIdAndStatus(String customerId, CreditStatus status) {
		return Single.fromPublisher(repository.existsByCustomerIdAndStatus(customerId, status));
	}

	/**
	 * Deletes a credit product by identifier.
	 *
	 * @param id credit identifier
	 * @return completion signal
	 */
	@Override
	public Completable deleteById(String id) {
		return Completable.fromPublisher(repository.deleteById(id));
	}
}
