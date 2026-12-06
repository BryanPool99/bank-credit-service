package com.bank.credit.domain;

/**
 * Minimal customer data required by credit business rules.
 *
 * @param id customer identifier
 * @param customerType customer classification
 */
public record CustomerProfile(String id, CustomerType customerType) {
}
