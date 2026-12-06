package com.bank.credit.infrastructure.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bank.credit.application.exception.CreditRuleViolationException;
import com.bank.credit.application.port.in.CreditUseCase;
import com.bank.credit.domain.Credit;
import com.bank.credit.domain.CreditType;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Verifies the OpenAPI-backed credit routes and HTTP responses.
 */
@WebFluxTest(
		controllers = CreditController.class,
		properties = "spring.cloud.config.enabled=false")
@Import({CreditRestMapper.class, CreditExceptionHandler.class})
class CreditControllerTest {

	@Autowired
	private WebTestClient webTestClient;

	@MockitoBean
	private CreditUseCase creditUseCase;

	/**
	 * Verifies credit creation returns the generated API response.
	 */
	@Test
	void createCreditUsesOpenApiRouteAndReturnsCreatedResponse() {
		when(creditUseCase.create(any())).thenReturn(Single.just(credit()));

		webTestClient.post()
				.uri("/api/v1/credits")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "customerId": "customer-1",
						  "creditType": "PERSONAL",
						  "creditLimit": 5000.00
						}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo("credit-1")
				.jsonPath("$.creditType").isEqualTo("PERSONAL")
				.jsonPath("$.availableBalance").isEqualTo(4500.00);
	}

	/**
	 * Verifies the customer route returns the mapped credit list.
	 */
	@Test
	void getCreditsByCustomerReturnsCreditList() {
		when(creditUseCase.findByCustomerId("customer-1")).thenReturn(Flowable.just(credit()));

		webTestClient.get()
				.uri("/api/v1/credits/customer/customer-1")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].customerId").isEqualTo("customer-1")
				.jsonPath("$[0].creditLimit").isEqualTo(5000.00);
	}

	/**
	 * Verifies the collection route returns all credit products.
	 */
	@Test
	void getAllCreditsReturnsCreditList() {
		when(creditUseCase.findAll()).thenReturn(Flowable.just(credit()));

		webTestClient.get()
				.uri("/api/v1/credits")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$[0].id").isEqualTo("credit-1");
	}

	/**
	 * Verifies the identifier route returns one credit product.
	 */
	@Test
	void getCreditByIdReturnsCredit() {
		when(creditUseCase.findById("credit-1")).thenReturn(Single.just(credit()));

		webTestClient.get()
				.uri("/api/v1/credits/credit-1")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.customerId").isEqualTo("customer-1")
				.jsonPath("$.outstandingDebt").isEqualTo(500.00);
	}

	/**
	 * Verifies a partial update returns the updated credit representation.
	 */
	@Test
	void patchCreditReturnsUpdatedCredit() {
		when(creditUseCase.update(any(), any())).thenReturn(Single.just(credit()));

		webTestClient.patch()
				.uri("/api/v1/credits/credit-1")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "availableBalance": 4500.00,
						  "outstandingDebt": 500.00
						}
						""")
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.id").isEqualTo("credit-1");
	}

	/**
	 * Verifies deletion returns HTTP 204 after successful completion.
	 */
	@Test
	void deleteCreditReturnsNoContent() {
		when(creditUseCase.delete("credit-1")).thenReturn(Completable.complete());

		webTestClient.delete()
				.uri("/api/v1/credits/credit-1")
				.exchange()
				.expectStatus().isNoContent();
	}

	/**
	 * Verifies business rule violations return HTTP 422.
	 */
	@Test
	void createCreditReturnsUnprocessableEntityForRuleViolation() {
		when(creditUseCase.create(any()))
				.thenReturn(Single.error(new CreditRuleViolationException("invalid credit")));

		webTestClient.post()
				.uri("/api/v1/credits")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "customerId": "customer-1",
						  "creditType": "PERSONAL",
						  "creditLimit": 5000.00
						}
						""")
				.exchange()
				.expectStatus().value(status -> assertEquals(422, status));
	}

	/**
	 * Verifies schema constraints reject a non-positive credit limit with HTTP 400.
	 */
	@Test
	void createCreditRejectsSchemaInvalidLimit() {
		webTestClient.post()
				.uri("/api/v1/credits")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{
						  "customerId": "customer-1",
						  "creditType": "PERSONAL",
						  "creditLimit": 0
						}
						""")
				.exchange()
				.expectStatus().isBadRequest();
	}

	/**
	 * Supplies a representative credit response for controller tests.
	 *
	 * @return valid personal credit
	 */
	private Credit credit() {
		return new Credit(
				"credit-1",
				"customer-1",
				CreditType.PERSONAL,
				new BigDecimal("5000"),
				new BigDecimal("4500"),
				new BigDecimal("500"),
				null);
	}
}
