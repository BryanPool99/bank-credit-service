package com.bank.credit.application.port.in;

import com.bank.credit.domain.Credit;
import com.bank.credit.domain.CreditOpening;
import com.bank.credit.domain.CreditUpdate;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

/**
 * Declares the application operations for credit products.
 */
public interface CreditUseCase {

	/**
	 * Opens a credit product after validating its customer.
	 *
	 * @param opening requested credit data
	 * @return persisted credit product
	 */
	Single<Credit> create(CreditOpening opening);

	/**
	 * Streams all credit products.
	 *
	 * @return stream of credit products
	 */
	Flowable<Credit> findAll();

	/**
	 * Finds a credit product by identifier.
	 *
	 * @param id credit identifier
	 * @return matching credit product
	 */
	Single<Credit> findById(String id);

	/**
	 * Streams products owned by one customer.
	 *
	 * @param customerId customer identifier
	 * @return matching credit products
	 */
	Flowable<Credit> findByCustomerId(String customerId);

	/**
	 * Applies a partial update to a credit product.
	 *
	 * @param id credit identifier
	 * @param update requested changes
	 * @return updated credit product
	 */
	Single<Credit> update(String id, CreditUpdate update);

	/**
	 * Deletes a credit product after verifying that it exists.
	 *
	 * @param id credit identifier
	 * @return completion signal
	 */
	Completable delete(String id);

	/**
	 * Reconciles persisted statuses with the current debt situation and publishes
	 * the resulting transitions.
	 *
	 * @return completion signal
	 */
	Completable reconcileOverdueDebts();
}
