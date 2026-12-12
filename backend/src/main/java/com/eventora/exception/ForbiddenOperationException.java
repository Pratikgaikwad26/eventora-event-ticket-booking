package com.eventora.exception;

/**
 * Thrown when an authenticated user attempts an action on a resource they do not own.
 */
public class ForbiddenOperationException extends RuntimeException {

	public ForbiddenOperationException(String message) {
		super(message);
	}
}
