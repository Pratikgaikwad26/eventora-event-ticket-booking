package com.eventora.service;

import com.eventora.dto.AuthResponse;
import com.eventora.dto.LoginRequest;
import com.eventora.dto.RegisterRequest;
import com.eventora.dto.UserResponse;
import com.eventora.entity.Role;
import com.eventora.entity.User;
import com.eventora.exception.DuplicateResourceException;
import com.eventora.repository.UserRepository;
import com.eventora.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles user registration, login authentication, and current-user lookup.
 */
@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService
	) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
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

	public AuthResponse login(LoginRequest request) {
		String normalizedEmail = request.email().trim().toLowerCase();

		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
		);

		User user = userRepository.findByEmail(normalizedEmail)
				.orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

		String token = jwtService.generateToken(user);
		return AuthResponse.bearer(token, UserResponse.from(user));
	}

	@Transactional(readOnly = true)
	public UserResponse getCurrentUser(String email) {
		User user = userRepository.findByEmail(email.trim().toLowerCase())
				.orElseThrow(() -> new BadCredentialsException("Authenticated user not found"));
		return UserResponse.from(user);
	}
}
