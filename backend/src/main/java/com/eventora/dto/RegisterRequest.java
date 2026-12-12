package com.eventora.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for user registration. Role is intentionally omitted so clients cannot self-assign ADMIN.
 */
public record RegisterRequest(
		@NotBlank(message = "Name is required")
		@Size(max = 100, message = "Name must not exceed 100 characters")
		String name,

		@NotBlank(message = "Email is required")
		@Email(message = "Please provide a valid email address")
		@Size(max = 150, message = "Email must not exceed 150 characters")
		String email,

		@NotBlank(message = "Password is required")
		@Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
		String password
) {
}
