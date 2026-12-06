package com.bank.credit.infrastructure.rest;

import com.bank.credit.application.exception.CreditNotFoundException;
import com.bank.credit.application.exception.CreditRuleViolationException;
import com.bank.credit.application.exception.CustomerNotFoundException;
import com.bank.credit.application.exception.CustomerServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;

/**
 * Converts credit application errors into stable HTTP responses.
 */
@RestControllerAdvice
public class CreditExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(CreditExceptionHandler.class);

	/**
	 * Translates request schema validation failures into HTTP 400.
	 *
	 * @param exception invalid request data
	 * @return empty HTTP 400 response
	 */
	@ExceptionHandler(WebExchangeBindException.class)
	public ResponseEntity<Void> handleValidation(WebExchangeBindException exception) {
		log.warn("Credit request rejected: schema validation failed");
		return ResponseEntity.badRequest().build();
	}

	/**
	 * Translates missing credits or customers into HTTP 404.
	 *
	 * @param exception missing-resource exception
	 * @return empty HTTP 404 response
	 */
	@ExceptionHandler({CreditNotFoundException.class, CustomerNotFoundException.class})
	public ResponseEntity<Void> handleNotFound(RuntimeException exception) {
		log.warn("Credit request rejected: resource not found");
		return ResponseEntity.notFound().build();
	}

	/**
	 * Translates business rule violations into HTTP 422.
	 *
	 * @param exception violated credit rule
	 * @return empty HTTP 422 response
	 */
	@ExceptionHandler(CreditRuleViolationException.class)
	public ResponseEntity<Void> handleRuleViolation(CreditRuleViolationException exception) {
		log.warn("Credit request rejected: business rule violation");
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
	}

	/**
	 * Translates invalid credit values into HTTP 422.
	 *
	 * @param exception invalid domain value
	 * @return empty HTTP 422 response
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Void> handleInvalidCredit(IllegalArgumentException exception) {
		log.warn("Credit request rejected: invalid credit data");
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
	}

	/**
	 * Signals that customer validation could not be completed.
	 *
	 * @param exception downstream customer service failure
	 * @return empty HTTP 503 response
	 */
	@ExceptionHandler(CustomerServiceUnavailableException.class)
	public ResponseEntity<Void> handleCustomerServiceUnavailable(CustomerServiceUnavailableException exception) {
		log.error("Unable to validate customer with customer-service", exception);
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
	}

	/**
	 * Logs unexpected failures and returns a generic HTTP 500 response.
	 *
	 * @param exception unexpected request failure
	 * @return empty HTTP 500 response
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<Void> handleUnexpected(Exception exception) {
		log.error("Unexpected error while handling credit request", exception);
		return ResponseEntity.internalServerError().build();
	}
}
