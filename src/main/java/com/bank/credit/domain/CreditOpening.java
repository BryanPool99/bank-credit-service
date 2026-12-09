package com.bank.credit.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contains the data required to open a credit product.
 *
 * @param customerId owning customer identifier
 * @param creditType product classification
 * @param creditLimit approved credit limit
 * @param availableBalance initial available credit
 * @param outstandingDebt initial outstanding debt
 * @param cardNumber card number for a credit card product
 * @param dueDate date on which the initial debt becomes overdue, defaults to 30 days
 */
public record CreditOpening(
		String customerId,
		CreditType creditType,
		BigDecimal creditLimit,
		BigDecimal availableBalance,
		BigDecimal outstandingDebt,
		String cardNumber,
		LocalDate dueDate) {

	/**
	 * Creates opening data without an explicit due date.
	 *
	 * @param customerId owning customer identifier
	 * @param creditType product classification
	 * @param creditLimit approved credit limit
	 * @param availableBalance initial available credit
	 * @param outstandingDebt initial outstanding debt
	 * @param cardNumber card number for a credit card product
	 */
	public CreditOpening(
			String customerId,
			CreditType creditType,
			BigDecimal creditLimit,
			BigDecimal availableBalance,
			BigDecimal outstandingDebt,
			String cardNumber) {
		this(customerId, creditType, creditLimit, availableBalance, outstandingDebt, cardNumber, null);
	}
}
