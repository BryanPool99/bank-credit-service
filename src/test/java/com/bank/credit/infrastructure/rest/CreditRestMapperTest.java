package com.bank.credit.infrastructure.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bank.credit.domain.Credit;
import com.bank.credit.domain.CreditType;
import com.bank.credit.infrastructure.rest.generated.model.CreditRequest;
import com.bank.credit.infrastructure.rest.generated.model.CreditResponse;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Verifies mapping between generated API models and the credit domain.
 */
class CreditRestMapperTest {

	private final CreditRestMapper mapper = new CreditRestMapper();

	/**
	 * Maps create data from the OpenAPI request into a domain opening command.
	 */
	@Test
	void toOpeningMapsRequestFields() {
		CreditRequest request = new CreditRequest(
				"customer-1",
				CreditRequest.CreditTypeEnum.PERSONAL,
				new BigDecimal("5000"));
		request.setOutstandingDebt(BigDecimal.ZERO);

		var opening = mapper.toOpening(request);

		assertEquals("customer-1", opening.customerId());
		assertEquals(CreditType.PERSONAL, opening.creditType());
		assertEquals(new BigDecimal("5000"), opening.creditLimit());
		assertEquals(BigDecimal.ZERO, opening.outstandingDebt());
	}

	/**
	 * Maps a domain credit into the generated OpenAPI response model.
	 */
	@Test
	void toResponseMapsCreditFields() {
		Credit credit = new Credit(
				"credit-1",
				"customer-1",
				CreditType.PERSONAL,
				new BigDecimal("5000"),
				new BigDecimal("4500"),
				new BigDecimal("500"),
				null);

		CreditResponse response = mapper.toResponse(credit);

		assertEquals("credit-1", response.getId());
		assertEquals("customer-1", response.getCustomerId());
		assertEquals(CreditResponse.CreditTypeEnum.PERSONAL, response.getCreditType());
		assertEquals(new BigDecimal("4500"), response.getAvailableBalance());
		assertEquals(new BigDecimal("500"), response.getOutstandingDebt());
	}
}
