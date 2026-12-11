package com.bank.credit.domain;

/**
 * Lifecycle status of a credit product regarding its payment obligations.
 */
public enum CreditStatus {

	/**
	 * The product has no past-due debt.
	 */
	ACTIVE,

	/**
	 * The product has outstanding debt past its due date.
	 */
	OVERDUE
}
