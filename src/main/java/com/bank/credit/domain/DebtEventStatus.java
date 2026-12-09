package com.bank.credit.domain;

/**
 * Transition reported when a credit product becomes or stops being overdue.
 */
public enum DebtEventStatus {

	/**
	 * The product just became overdue.
	 */
	DETECTED,

	/**
	 * The product no longer has overdue debt.
	 */
	CLEARED
}
