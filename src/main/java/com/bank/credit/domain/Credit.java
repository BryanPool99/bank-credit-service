package com.bank.credit.domain;

import java.math.BigDecimal;

/**
 * Represents an active credit product and validates its financial invariants.
 *
 * @param id persistence identifier
 * @param customerId owning customer identifier
 * @param creditType product classification
 * @param creditLimit approved credit limit
 * @param availableBalance unused credit
 * @param outstandingDebt current debt
 * @param cardNumber credit card number, when the product is a card
 */
public record Credit(
		String id,
		String customerId,
		CreditType creditType,
		BigDecimal creditLimit,
		BigDecimal availableBalance,
		BigDecimal outstandingDebt,
		String cardNumber) {

	/**
	 * Validates required values, card-specific data, and credit-limit totals.
	 */
	public Credit {
		if (customerId == null || customerId.isBlank()) {
			throw new IllegalArgumentException("Customer identifier is required");
		}
		if (creditType == null || creditLimit == null || availableBalance == null || outstandingDebt == null) {
			throw new IllegalArgumentException("Credit type, limit, available balance, and debt are required");
		}

		if (creditLimit.signum() <= 0) {
			throw new IllegalArgumentException("Credit limit must be greater than zero");
		}
		if (availableBalance.signum() < 0 || outstandingDebt.signum() < 0) {
			throw new IllegalArgumentException("Available balance and outstanding debt must not be negative");
		}
		if (availableBalance.add(outstandingDebt).compareTo(creditLimit) > 0) {
			throw new IllegalArgumentException("Available balance and outstanding debt must not exceed the credit limit");
		}
		if (creditType == CreditType.CREDIT_CARD && (cardNumber == null || cardNumber.isBlank())) {
			throw new IllegalArgumentException("Credit card products require a card number");
		}
		if (creditType != CreditType.CREDIT_CARD && cardNumber != null) {
			throw new IllegalArgumentException("Only credit card products may have a card number");
		}
	}

	/**
	 * Opens a product with initial balance defaults and a generated identifier.
	 *
	 * @param opening requested credit data
	 * @param id generated product identifier
	 * @return validated credit product
	 */
	public static Credit open(CreditOpening opening, String id) {
		if (opening == null) {
			throw new IllegalArgumentException("Credit opening data is required");
		}
		if (opening.creditLimit() == null) {
			throw new IllegalArgumentException("Credit limit is required");
		}
		BigDecimal availableBalance = opening.availableBalance() == null
				? opening.creditLimit()
				: opening.availableBalance();
		BigDecimal outstandingDebt = opening.outstandingDebt() == null
				? BigDecimal.ZERO
				: opening.outstandingDebt();
		String cardNumber = opening.cardNumber() == null ? null : opening.cardNumber().trim();

		return new Credit(
				id,
				opening.customerId(),
				opening.creditType(),
				opening.creditLimit(),
				availableBalance,
				outstandingDebt,
				cardNumber);
	}

	/**
	 * Returns a validated copy with the supplied non-null values applied.
	 *
	 * @param update requested credit changes
	 * @return updated credit product
	 */
	public Credit apply(CreditUpdate update) {
		if (update == null) {
			throw new IllegalArgumentException("Credit update is required");
		}
		return new Credit(
				id,
				customerId,
				creditType,
				update.creditLimit() == null ? creditLimit : update.creditLimit(),
				update.availableBalance() == null ? availableBalance : update.availableBalance(),
				update.outstandingDebt() == null ? outstandingDebt : update.outstandingDebt(),
				cardNumber);
	}
}
