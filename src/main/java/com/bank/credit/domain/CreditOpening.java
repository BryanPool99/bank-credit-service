package com.bank.credit.domain;

import java.math.BigDecimal;

/**
 * Contains the data required to open a credit product.
 *
 * @param customerId owning customer identifier
 * @param creditType product classification
 * @param creditLimit approved credit limit
 * @param availableBalance initial available credit
 * @param outstandingDebt initial outstanding debt
 * @param cardNumber card number for a credit card product
 */
public record CreditOpening(
		String customerId,
		CreditType creditType,
		BigDecimal creditLimit,
		BigDecimal availableBalance,
		BigDecimal outstandingDebt,
		String cardNumber) {
}
