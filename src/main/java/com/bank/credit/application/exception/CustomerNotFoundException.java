package com.bank.credit.application.exception;

/**
 * Signals that the referenced customer does not exist.
 */
public class CustomerNotFoundException extends RuntimeException {

	/**
	 * Creates a not-found error for the requested customer identifier.
	 *
	 * @param customerId missing customer identifier
	 */
	public CustomerNotFoundException(String customerId) {
		super("Customer not found: " + customerId);
	}
}
