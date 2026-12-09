package com.bank.credit.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Verifies credit product defaults and financial invariants.
 */
class CreditTest {

	/**
	 * Defaults omitted available balance and debt to the full limit and zero.
	 */
	@Test
	void openAppliesInitialBalanceDefaults() {
		Credit credit = Credit.open(
				new CreditOpening("customer-1", CreditType.PERSONAL, new BigDecimal("5000"), null, null, null),
				"credit-1");

		assertEquals(new BigDecimal("5000"), credit.availableBalance());
		assertEquals(BigDecimal.ZERO, credit.outstandingDebt());
	}

	/**
	 * Rejects a credit card without its required card number.
	 */
	@Test
	void openRequiresCardNumberForCreditCard() {
		CreditOpening opening = new CreditOpening(
				"customer-1", CreditType.CREDIT_CARD, new BigDecimal("5000"), null, null, null);

		assertThrows(IllegalArgumentException.class, () -> Credit.open(opening, "credit-1"));
	}

	/**
	 * Rejects available balance and debt totals above the approved limit.
	 */
	@Test
	void openRejectsBalanceTotalsAboveCreditLimit() {
		CreditOpening opening = new CreditOpening(
				"customer-1",
				CreditType.PERSONAL,
				new BigDecimal("5000"),
				new BigDecimal("4500"),
				new BigDecimal("600"),
				null);

		assertThrows(IllegalArgumentException.class, () -> Credit.open(opening, "credit-1"));
	}

	/**
	 * Applies partial updates without changing omitted values.
	 */
	@Test
	void applyPreservesOmittedValues() {
		Credit credit = Credit.open(
				new CreditOpening(
						"customer-1",
						CreditType.PERSONAL,
						new BigDecimal("5000"),
						new BigDecimal("4500"),
						new BigDecimal("500"),
						null),
				"credit-1");

		Credit updated = credit.apply(new CreditUpdate(new BigDecimal("6000"), null, null));

		assertEquals(new BigDecimal("6000"), updated.creditLimit());
		assertEquals(new BigDecimal("4500"), updated.availableBalance());
		assertEquals(new BigDecimal("500"), updated.outstandingDebt());
	}

	/**
	 * Rejects a limit update that no longer covers the available balance and debt.
	 */
	@Test
	void applyRejectsLimitBelowCurrentCreditTotals() {
		Credit credit = Credit.open(
				new CreditOpening(
						"customer-1",
						CreditType.PERSONAL,
						new BigDecimal("5000"),
						new BigDecimal("4500"),
						new BigDecimal("500"),
						null),
				"credit-1");

		assertThrows(
				IllegalArgumentException.class,
				() -> credit.apply(new CreditUpdate(new BigDecimal("4000"), null, null)));
	}

	/**
	 * Defaults the due date and keeps a fresh product active.
	 */
	@Test
	void openDefaultsDueDateAndActiveStatus() {
		LocalDate today = LocalDate.of(2026, 1, 1);

		Credit credit = Credit.open(
				new CreditOpening("customer-1", CreditType.PERSONAL, new BigDecimal("5000"), null, null, null),
				"credit-1",
				today);

		assertEquals(today.plusDays(Credit.DEFAULT_TERM_DAYS), credit.dueDate());
		assertEquals(CreditStatus.ACTIVE, credit.status());
	}

	/**
	 * Marks a product overdue when debt remains past its due date.
	 */
	@Test
	void reconciledMarksOverdueDebt() {
		LocalDate today = LocalDate.of(2026, 2, 1);
		Credit credit = new Credit("credit-1", "customer-1", CreditType.PERSONAL,
				new BigDecimal("5000"), new BigDecimal("4500"), new BigDecimal("500"), null,
				today.minusDays(1), CreditStatus.ACTIVE);

		Credit reconciled = credit.reconciled(today);

		assertEquals(CreditStatus.OVERDUE, reconciled.status());
	}

	/**
	 * Clears the overdue status once the debt is fully paid.
	 */
	@Test
	void reconciledClearsPaidDebt() {
		LocalDate today = LocalDate.of(2026, 2, 1);
		Credit credit = new Credit("credit-1", "customer-1", CreditType.PERSONAL,
				new BigDecimal("5000"), new BigDecimal("5000"), BigDecimal.ZERO, null,
				today.minusDays(1), CreditStatus.OVERDUE);

		Credit reconciled = credit.reconciled(today);

		assertEquals(CreditStatus.ACTIVE, reconciled.status());
	}
}
