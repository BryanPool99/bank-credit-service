package com.bank.credit.infrastructure.customer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Provides the WebClient builder used by outbound HTTP adapters.
 */
@Configuration(proxyBeanMethods = false)
public class CustomerWebClientConfiguration {

	/**
	 * Creates a reusable WebClient builder.
	 *
	 * @return WebClient builder
	 */
	@Bean
	public WebClient.Builder webClientBuilder() {
		return WebClient.builder();
	}
}
