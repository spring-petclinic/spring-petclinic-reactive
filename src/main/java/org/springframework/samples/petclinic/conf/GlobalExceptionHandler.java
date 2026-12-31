package org.springframework.samples.petclinic.conf;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

import com.datastax.oss.driver.api.core.DriverException;

import jakarta.validation.ConstraintViolationException;

/**
 * Global WebFlux exception handler translating validation, input, and Cassandra errors
 * into structured HTTP responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(WebExchangeBindException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> handleValidationException(WebExchangeBindException ex) {
		Map<String, String> errors = new LinkedHashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			errors.put(error.getField(), error.getDefaultMessage());
		}
		return errors;
	}

	@ExceptionHandler(ConstraintViolationException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> handleConstraintViolation(ConstraintViolationException ex) {
		Map<String, String> errors = new LinkedHashMap<>();
		ex.getConstraintViolations()
				.forEach(violation -> errors.put(violation.getPropertyPath().toString(), violation.getMessage()));
		return errors;
	}

	@ExceptionHandler({ IllegalArgumentException.class, ServerWebInputException.class })
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Map<String, String> handleBadRequest(Exception ex) {
		return Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Invalid request");
	}

	@ExceptionHandler(DriverException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public Map<String, String> handleDriverException(DriverException ex) {
		return Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Cassandra driver error");
	}

}
