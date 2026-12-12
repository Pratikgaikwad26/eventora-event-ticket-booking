package com.eventora.exception;

/**
 * Thrown when a request violates a domain or validation business rule.
 */
public class BadRequestException extends RuntimeException {

	public BadRequestException(String message) {
		super(message);
	}
}
