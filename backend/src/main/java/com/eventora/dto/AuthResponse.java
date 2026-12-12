package com.eventora.dto;

/**
 * Response payload returned upon successful login containing the JWT and user summary.
 */
public record AuthResponse(
		String token,
		String tokenType,
		UserResponse user
) {
	public static AuthResponse bearer(String token, UserResponse user) {
		return new AuthResponse(token, "Bearer", user);
	}
}
