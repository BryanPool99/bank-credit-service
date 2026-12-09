package com.bank.credit.application.port.out;

import com.bank.credit.domain.Credit;
import com.bank.credit.domain.DebtEventStatus;

/**
 * Publishes credit lifecycle events to other microservices.
 */
public interface CreditEventPublisherPort {

	/**
	 * Publishes an overdue-debt transition for a credit product.
	 *
	 * @param credit affected credit product
	 * @param status transition that occurred
	 * @param reason human-readable justification
	 */
	void publishOverdueDebt(Credit credit, DebtEventStatus status, String reason);
}
