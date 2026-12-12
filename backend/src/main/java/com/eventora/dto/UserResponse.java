package com.eventora.dto;

import com.eventora.entity.Role;
import com.eventora.entity.User;

import java.time.LocalDateTime;

/**
 * Safe public representation of a user without exposing password hashes.
 */
public record UserResponse(
		Long id,
		String name,
		String email,
		Role role,
		LocalDateTime createdAt
) {
	public static UserResponse from(User user) {
		return new UserResponse(
				user.getId(),
				user.getName(),
				user.getEmail(),
				user.getRole(),
				user.getCreatedAt()
		);
	}
}
