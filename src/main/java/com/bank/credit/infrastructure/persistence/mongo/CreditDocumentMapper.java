package com.bank.credit.infrastructure.persistence.mongo;

import com.bank.credit.domain.Credit;
import org.springframework.stereotype.Component;

/**
 * Maps MongoDB documents to and from credit domain objects.
 */
@Component
public class CreditDocumentMapper {

	/**
	 * Converts a domain credit into its MongoDB document.
	 *
	 * @param credit domain credit
	 * @return persistence document
	 */
	public CreditDocument toDocument(Credit credit) {
		return new CreditDocument(
				credit.id(),
				credit.customerId(),
				credit.creditType(),
				credit.creditLimit(),
				credit.availableBalance(),
				credit.outstandingDebt(),
				credit.cardNumber(),
				credit.dueDate(),
				credit.status());
	}

	/**
	 * Converts a MongoDB document into a validated domain credit.
	 *
	 * @param document persistence document
	 * @return domain credit
	 */
	public Credit toDomain(CreditDocument document) {
		return new Credit(
				document.getId(),
				document.getCustomerId(),
				document.getCreditType(),
				document.getCreditLimit(),
				document.getAvailableBalance(),
				document.getOutstandingDebt(),
				document.getCardNumber(),
				document.getDueDate(),
				document.getStatus());
	}
}
