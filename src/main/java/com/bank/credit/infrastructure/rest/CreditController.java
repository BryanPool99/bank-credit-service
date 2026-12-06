package com.bank.credit.infrastructure.rest;

import com.bank.credit.application.port.in.CreditUseCase;
import com.bank.credit.infrastructure.rest.generated.api.CreditsApi;
import com.bank.credit.infrastructure.rest.generated.model.CreditRequest;
import com.bank.credit.infrastructure.rest.generated.model.CreditResponse;
import com.bank.credit.infrastructure.rest.generated.model.CreditUpdateRequest;
import io.reactivex.rxjava3.core.Single;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adapts the generated credit REST API to application use cases.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CreditController implements CreditsApi {

	private final CreditUseCase creditUseCase;

	private final CreditRestMapper mapper;

	/**
	 * Creates a credit product and returns the created resource.
	 *
	 * @param creditRequest product data from the request body
	 * @return created product with HTTP status 201
	 */
	@Override
	public Single<ResponseEntity<CreditResponse>> createCredit(CreditRequest creditRequest) {
		return Single.defer(() -> creditUseCase.create(mapper.toOpening(creditRequest)))
				.map(mapper::toResponse)
				.map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
	}

	/**
	 * Deletes the credit product identified by the path parameter.
	 *
	 * @param id credit identifier
	 * @return empty response with HTTP status 204
	 */
	@Override
	public Single<ResponseEntity<Void>> deleteCredit(String id) {
		return creditUseCase.delete(id)
				.andThen(Single.fromCallable(() -> ResponseEntity.noContent().build()));
	}

	/**
	 * Retrieves all credit products.
	 *
	 * @return all credit products with HTTP status 200
	 */
	@Override
	public Single<ResponseEntity<List<CreditResponse>>> getAllCredits() {
		return creditUseCase.findAll()
				.toList()
				.map(credits -> credits.stream().map(mapper::toResponse).toList())
				.map(ResponseEntity::ok);
	}

	/**
	 * Retrieves a credit product by identifier.
	 *
	 * @param id credit identifier
	 * @return credit response with HTTP status 200
	 */
	@Override
	public Single<ResponseEntity<CreditResponse>> getCreditById(String id) {
		return creditUseCase.findById(id)
				.map(mapper::toResponse)
				.map(ResponseEntity::ok);
	}

	/**
	 * Retrieves all products belonging to a customer.
	 *
	 * @param customerId customer identifier
	 * @return customer products with HTTP status 200
	 */
	@Override
	public Single<ResponseEntity<List<CreditResponse>>> getCreditsByCustomerId(String customerId) {
		return creditUseCase.findByCustomerId(customerId)
				.toList()
				.map(credits -> credits.stream().map(mapper::toResponse).toList())
				.map(ResponseEntity::ok);
	}

	/**
	 * Applies the supplied non-null fields to a credit product.
	 *
	 * @param id credit identifier
	 * @param creditUpdateRequest requested changes
	 * @return updated credit response with HTTP status 200
	 */
	@Override
	public Single<ResponseEntity<CreditResponse>> patchCredit(String id, CreditUpdateRequest creditUpdateRequest) {
		return Single.defer(() -> creditUseCase.update(id, mapper.toUpdate(creditUpdateRequest)))
				.map(mapper::toResponse)
				.map(ResponseEntity::ok);
	}
}
