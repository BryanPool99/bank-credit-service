package com.bank.credit.domain;

import java.math.BigDecimal;

/**
 * Contains the optional values that can be changed on a credit product.
 *
 * @param creditLimit new credit limit
 * @param availableBalance new available balance
 * @param outstandingDebt new outstanding debt
 */
public record CreditUpdate(
		BigDecimal creditLimit,
		BigDecimal availableBalance,
		BigDecimal outstandingDebt) {
}
