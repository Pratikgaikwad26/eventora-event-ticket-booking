package com.eventora.exception;

/**
 * Thrown when attempting to create or update a resource with a duplicate unique field (e.g., email or eventCode).
 */
public class DuplicateResourceException extends RuntimeException {

	public DuplicateResourceException(String message) {
		super(message);
	}
}
