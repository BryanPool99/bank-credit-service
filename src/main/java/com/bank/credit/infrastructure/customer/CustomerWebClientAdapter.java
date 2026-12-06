package com.bank.credit.infrastructure.customer;

import com.bank.credit.application.exception.CustomerNotFoundException;
import com.bank.credit.application.exception.CustomerServiceUnavailableException;
import com.bank.credit.application.port.out.CustomerLookupPort;
import com.bank.credit.domain.CustomerProfile;
import io.reactivex.rxjava3.core.Single;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

/**
 * Retrieves and validates customer profiles through customer-service.
 */
@Component
public class CustomerWebClientAdapter implements CustomerLookupPort {

	private final WebClient webClient;

	/**
	 * Creates a WebClient with its base URL supplied by Config Server.
	 *
	 * @param builder Spring-managed WebClient builder
	 * @param customerServiceUrl customer-service API base URL
	 */
	public CustomerWebClientAdapter(
			WebClient.Builder builder,
			@Value("${services.customer.url}") String customerServiceUrl) {
		this.webClient = builder.baseUrl(customerServiceUrl).build();
	}

	/**
	 * Retrieves a customer and maps downstream errors to application failures.
	 *
	 * @param customerId customer identifier
	 * @return minimal customer profile
	 */
	@Override
	public Single<CustomerProfile> findById(String customerId) {
		Mono<CustomerProfile> profile = webClient.get()
				.uri("/{customerId}", customerId)
				.retrieve()
				.onStatus(status -> status.value() == 404,
						response -> Mono.error(new CustomerNotFoundException(customerId)))
				.onStatus(HttpStatusCode::isError,
						response -> response.createException().map(CustomerServiceUnavailableException::new))
				.bodyToMono(CustomerServiceResponse.class)
				.switchIfEmpty(Mono.error(new CustomerServiceUnavailableException(
						"Customer service returned an empty response")))
				.map(response -> {
					if (response.id() == null || response.customerType() == null) {
						throw new CustomerServiceUnavailableException(
								"Customer service returned an incomplete customer profile");
					}
					return new CustomerProfile(response.id(), response.customerType());
				})
				.onErrorMap(WebClientRequestException.class, CustomerServiceUnavailableException::new);
		return Single.fromPublisher(profile);
	}
}
