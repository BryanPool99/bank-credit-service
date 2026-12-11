package com.bank.credit.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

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
 * @param dueDate date on which the outstanding debt becomes overdue
 * @param status current overdue status
 */
public record Credit(
		String id,
		String customerId,
		CreditType creditType,
		BigDecimal creditLimit,
		BigDecimal availableBalance,
		BigDecimal outstandingDebt,
		String cardNumber,
		LocalDate dueDate,
		CreditStatus status) {

	/**
	 * Default number of days until a newly opened product becomes overdue.
	 */
	public static final int DEFAULT_TERM_DAYS = 30;

	/**
	 * Creates a credit product without an explicit due date, kept for compatibility.
	 *
	 * @param id persistence identifier
	 * @param customerId owning customer identifier
	 * @param creditType product classification
	 * @param creditLimit approved credit limit
	 * @param availableBalance unused credit
	 * @param outstandingDebt current debt
	 * @param cardNumber credit card number
	 */
	public Credit(
			String id,
			String customerId,
			CreditType creditType,
			BigDecimal creditLimit,
			BigDecimal availableBalance,
			BigDecimal outstandingDebt,
			String cardNumber) {
		this(id, customerId, creditType, creditLimit, availableBalance, outstandingDebt, cardNumber, null, null);
	}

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
		status = status == null ? CreditStatus.ACTIVE : status;
	}

	/**
	 * Opens a product with initial balance defaults and a generated identifier.
	 *
	 * @param opening requested credit data
	 * @param id generated product identifier
	 * @return validated credit product
	 */
	public static Credit open(CreditOpening opening, String id) {
		return open(opening, id, LocalDate.now());
	}

	/**
	 * Opens a product using the supplied current date to resolve its due date.
	 *
	 * @param opening requested credit data
	 * @param id generated product identifier
	 * @param today current date
	 * @return validated credit product
	 */
	public static Credit open(CreditOpening opening, String id, LocalDate today) {
		if (opening == null) {
			throw new IllegalArgumentException("Credit opening data is required");
		}
		if (opening.creditLimit() == null) {
			throw new IllegalArgumentException("Credit limit is required");
		}
		Objects.requireNonNull(today, "Current date is required");
		BigDecimal availableBalance = opening.availableBalance() == null
				? opening.creditLimit()
				: opening.availableBalance();
		BigDecimal outstandingDebt = opening.outstandingDebt() == null
				? BigDecimal.ZERO
				: opening.outstandingDebt();
		String cardNumber = opening.cardNumber() == null ? null : opening.cardNumber().trim();
		LocalDate dueDate = opening.dueDate() == null ? today.plusDays(DEFAULT_TERM_DAYS) : opening.dueDate();

		Credit credit = new Credit(
				id,
				opening.customerId(),
				opening.creditType(),
				opening.creditLimit(),
				availableBalance,
				outstandingDebt,
				cardNumber,
				dueDate,
				CreditStatus.ACTIVE);
		return credit.withStatus(credit.isOverdue(today) ? CreditStatus.OVERDUE : CreditStatus.ACTIVE);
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
				cardNumber,
				update.dueDate() == null ? dueDate : update.dueDate(),
				status);
	}

	/**
	 * Determines whether the product has outstanding debt past its due date.
	 *
	 * @param today current date
	 * @return true when the debt is overdue
	 */
	public boolean isOverdue(LocalDate today) {
		return dueDate != null && dueDate.isBefore(today) && outstandingDebt.signum() > 0;
	}

	/**
	 * Returns a copy carrying the supplied lifecycle status.
	 *
	 * @param newStatus new status
	 * @return copy with the new status
	 */
	public Credit withStatus(CreditStatus newStatus) {
		return new Credit(id, customerId, creditType, creditLimit, availableBalance, outstandingDebt, cardNumber,
				dueDate, newStatus);
	}

	/**
	 * Reconciles the persisted status with the current obligation state.
	 *
	 * @param today current date
	 * @return copy carrying the status that matches the debt situation
	 */
	public Credit reconciled(LocalDate today) {
		CreditStatus target = isOverdue(today) ? CreditStatus.OVERDUE : CreditStatus.ACTIVE;
		return status == target ? this : withStatus(target);
	}
}
