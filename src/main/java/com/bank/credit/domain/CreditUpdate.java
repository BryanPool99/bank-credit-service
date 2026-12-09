package com.bank.credit.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contains the optional values that can be changed on a credit product.
 *
 * @param creditLimit new credit limit
 * @param availableBalance new available balance
 * @param outstandingDebt new outstanding debt
 * @param dueDate new due date
 */
public record CreditUpdate(
		BigDecimal creditLimit,
		BigDecimal availableBalance,
		BigDecimal outstandingDebt,
		LocalDate dueDate) {

	/**
	 * Creates an update without a due-date change.
	 *
	 * @param creditLimit new credit limit
	 * @param availableBalance new available balance
	 * @param outstandingDebt new outstanding debt
	 */
	public CreditUpdate(BigDecimal creditLimit, BigDecimal availableBalance, BigDecimal outstandingDebt) {
		this(creditLimit, availableBalance, outstandingDebt, null);
	}
}
