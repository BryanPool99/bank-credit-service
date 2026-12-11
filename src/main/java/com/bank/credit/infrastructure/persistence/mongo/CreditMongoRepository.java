package com.bank.credit.infrastructure.persistence.mongo;

import com.bank.credit.domain.CreditStatus;
import com.bank.credit.domain.CreditType;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Provides derived reactive MongoDB queries for credit products.
 */
public interface CreditMongoRepository extends ReactiveMongoRepository<CreditDocument, String> {

	/**
	 * Finds all products for a customer.
	 *
	 * @param customerId customer identifier
	 * @return matching persistence documents
	 */
	Flux<CreditDocument> findByCustomerId(String customerId);

	/**
	 * Checks whether a customer has a product of the specified type.
	 *
	 * @param customerId customer identifier
	 * @param creditType product classification
	 * @return whether a matching document exists
	 */
	Mono<Boolean> existsByCustomerIdAndCreditType(String customerId, CreditType creditType);

	/**
	 * Checks whether a customer has a product with the specified status.
	 *
	 * @param customerId customer identifier
	 * @param status lifecycle status
	 * @return whether a matching document exists
	 */
	Mono<Boolean> existsByCustomerIdAndStatus(String customerId, CreditStatus status);
}
