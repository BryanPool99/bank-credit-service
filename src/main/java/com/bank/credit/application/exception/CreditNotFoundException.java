package com.bank.credit.application.exception;

/**
 * Signals that a credit product does not exist.
 */
public class CreditNotFoundException extends RuntimeException {

	/**
	 * Creates a not-found error for the requested identifier.
	 *
	 * @param id missing credit identifier
	 */
	public CreditNotFoundException(String id) {
		super("Credit product not found: " + id);
	}
}
