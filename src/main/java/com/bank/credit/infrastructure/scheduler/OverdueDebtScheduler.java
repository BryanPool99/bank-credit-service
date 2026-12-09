package com.bank.credit.infrastructure.scheduler;

import com.bank.credit.application.port.in.CreditUseCase;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Periodically reconciles credit statuses and publishes overdue-debt transitions.
 */
@Component
@RequiredArgsConstructor
public class OverdueDebtScheduler {

	private static final Logger log = LoggerFactory.getLogger(OverdueDebtScheduler.class);

	private final CreditUseCase creditUseCase;

	/**
	 * Runs the reconciliation using the configured fixed delay.
	 */
	@Scheduled(fixedDelayString = "${bank.credit.overdue-check-interval-ms:60000}",
			initialDelayString = "${bank.credit.overdue-check-initial-delay-ms:15000}")
	public void reconcile() {
		creditUseCase.reconcileOverdueDebts()
				.doOnError(error -> log.error("Overdue debt reconciliation failed", error))
				.onErrorComplete()
				.subscribe(() -> log.debug("Overdue debt reconciliation finished"));
	}
}
