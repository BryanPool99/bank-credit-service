package com.bank.credit.infrastructure.customer;

import com.bank.credit.domain.CustomerType;

/**
 * Minimal JSON response returned by customer-service.
 *
 * @param id customer identifier
 * @param customerType customer classification
 */
public record CustomerServiceResponse(String id, CustomerType customerType) {
}
