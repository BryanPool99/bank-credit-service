package com.bank.credit.application.exception;

/**
 * Signals a violation of credit product business rules.
 */
public class CreditRuleViolationException extends RuntimeException {

	/**
	 * Creates a business-rule error with a descriptive message.
	 *
	 * @param message violated rule description
	 */
	public CreditRuleViolationException(String message) {
		super(message);
	}
}
