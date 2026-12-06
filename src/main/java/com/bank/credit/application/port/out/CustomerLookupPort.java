package com.bank.credit.application.port.out;

import com.bank.credit.domain.CustomerProfile;
import io.reactivex.rxjava3.core.Single;

/**
 * Defines the outbound lookup needed to validate a credit customer.
 */
public interface CustomerLookupPort {

	/**
	 * Retrieves a customer's identity and classification.
	 *
	 * @param customerId customer identifier
	 * @return minimal customer profile
	 */
	Single<CustomerProfile> findById(String customerId);
}
