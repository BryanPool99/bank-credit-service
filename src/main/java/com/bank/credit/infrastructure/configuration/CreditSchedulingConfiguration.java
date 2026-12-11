package com.bank.credit.infrastructure.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables the scheduled overdue-debt reconciliation.
 */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
public class CreditSchedulingConfiguration {
}
