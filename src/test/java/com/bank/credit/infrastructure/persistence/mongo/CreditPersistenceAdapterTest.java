package com.bank.credit.infrastructure.persistence.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.bank.credit.domain.Credit;
import com.bank.credit.domain.CreditType;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

/**
 * Verifies mapping and reactive persistence behavior.
 */
@ExtendWith(MockitoExtension.class)
class CreditPersistenceAdapterTest {

	@Mock
	private CreditMongoRepository repository;

	@Mock
	private CreditDocumentMapper mapper;

	@InjectMocks
	private CreditPersistenceAdapter adapter;

	/**
	 * Saves a credit and maps the persisted MongoDB document back to the domain.
	 */
	@Test
	void saveMapsToAndFromMongoDocument() {
		Credit credit = credit();
		CreditDocument document = document();
		when(mapper.toDocument(credit)).thenReturn(document);
		when(repository.save(any(CreditDocument.class))).thenReturn(Mono.just(document));
		when(mapper.toDomain(document)).thenReturn(credit);

		adapter.save(credit).test()
				.assertValue(credit)
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Checks whether a personal product already exists for a customer.
	 */
	@Test
	void existsByCustomerIdAndCreditTypeReturnsRepositoryResult() {
		when(repository.existsByCustomerIdAndCreditType("customer-1", CreditType.PERSONAL))
				.thenReturn(Mono.just(true));

		adapter.existsByCustomerIdAndCreditType("customer-1", CreditType.PERSONAL).test()
				.assertValue(Boolean.TRUE)
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Supplies a valid personal credit for adapter tests.
	 *
	 * @return valid credit product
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

	/**
	 * Supplies a MongoDB representation of the test credit.
	 *
	 * @return persistence document
	 */
	private CreditDocument document() {
		return new CreditDocument(
				"credit-1",
				"customer-1",
				CreditType.PERSONAL,
				new BigDecimal("5000"),
				new BigDecimal("4500"),
				new BigDecimal("500"),
				null,
				null,
				com.bank.credit.domain.CreditStatus.ACTIVE);
	}
}
