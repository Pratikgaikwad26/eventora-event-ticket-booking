package com.eventora.dto;

/**
 * Standard JSON error payload returned by centralized exception handling.
 */
public record ErrorResponse(
		String message,
		int status
) {
}
