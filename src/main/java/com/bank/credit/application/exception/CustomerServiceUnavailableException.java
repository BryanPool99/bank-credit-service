package com.bank.credit.application.exception;

/**
 * Signals that the customer service could not validate a customer.
 */
public class CustomerServiceUnavailableException extends RuntimeException {

	/**
	 * Creates an error describing the failed customer-service request.
	 *
	 * @param cause original downstream error
	 */
	public CustomerServiceUnavailableException(Throwable cause) {
		super("Customer service is unavailable", cause);
	}

	/**
	 * Creates an error with a specific downstream failure message.
	 *
	 * @param message failure description
	 */
	public CustomerServiceUnavailableException(String message) {
		super(message);
	}
}
