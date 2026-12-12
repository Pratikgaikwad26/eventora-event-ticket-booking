package com.eventora.service;

import com.eventora.dto.RegisterRequest;
import com.eventora.dto.UserResponse;
import com.eventora.entity.Role;
import com.eventora.entity.User;
import com.eventora.exception.DuplicateResourceException;
import com.eventora.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles user registration and authentication business logic.
 */
@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public UserResponse register(RegisterRequest request) {
		String normalizedEmail = request.email().trim().toLowerCase();

		if (userRepository.existsByEmail(normalizedEmail)) {
			throw new DuplicateResourceException("An account with this email already exists");
		}

		User user = new User(
				request.name().trim(),
				normalizedEmail,
				passwordEncoder.encode(request.password()),
				Role.USER
		);

		User savedUser = userRepository.save(user);
		return UserResponse.from(savedUser);
	}
}
