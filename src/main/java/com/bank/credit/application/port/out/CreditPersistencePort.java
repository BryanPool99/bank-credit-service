package com.bank.credit.application.port.out;

import com.bank.credit.domain.Credit;
import com.bank.credit.domain.CreditStatus;
import com.bank.credit.domain.CreditType;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

/**
 * Defines persistence operations required by the credit application.
 */
public interface CreditPersistencePort {

	/**
	 * Stores a credit product.
	 *
	 * @param credit credit product to persist
	 * @return persisted credit product
	 */
	Single<Credit> save(Credit credit);

	/**
	 * Streams all stored credit products.
	 *
	 * @return all credit products
	 */
	Flowable<Credit> findAll();

	/**
	 * Finds a credit product by identifier.
	 *
	 * @param id credit identifier
	 * @return matching product or empty
	 */
	Maybe<Credit> findById(String id);

	/**
	 * Streams products for a customer.
	 *
	 * @param customerId customer identifier
	 * @return matching credit products
	 */
	Flowable<Credit> findByCustomerId(String customerId);

	/**
	 * Checks whether a customer already has the specified credit type.
	 *
	 * @param customerId customer identifier
	 * @param creditType product classification
	 * @return true when a matching product exists
	 */
	Single<Boolean> existsByCustomerIdAndCreditType(String customerId, CreditType creditType);

	/**
	 * Checks whether a customer has a product with the supplied status.
	 *
	 * @param customerId customer identifier
	 * @param status expected lifecycle status
	 * @return true when a matching product exists
	 */
	Single<Boolean> existsByCustomerIdAndStatus(String customerId, CreditStatus status);

	/**
	 * Deletes a credit product by identifier.
	 *
	 * @param id credit identifier
	 * @return completion signal
	 */
	Completable deleteById(String id);
}
