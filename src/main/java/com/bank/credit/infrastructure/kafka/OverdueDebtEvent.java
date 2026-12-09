package com.bank.credit.infrastructure.kafka;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Event published when a credit product becomes or stops being overdue.
 *
 * @param eventId unique event identifier
 * @param customerId owning customer identifier
 * @param creditId affected credit identifier
 * @param status {@code DETECTED} or {@code CLEARED}
 * @param outstandingDebt debt amount at the time of the transition
 * @param dueDate due date that triggered the transition
 * @param reason human-readable justification
 * @param occurredAt transition timestamp
 */
public record OverdueDebtEvent(
		String eventId,
		String customerId,
		String creditId,
		String status,
		BigDecimal outstandingDebt,
		LocalDate dueDate,
		String reason,
		Instant occurredAt) {
}
