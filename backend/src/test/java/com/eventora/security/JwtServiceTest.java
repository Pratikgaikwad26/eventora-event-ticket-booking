package com.eventora.security;

import com.eventora.entity.Role;
import com.eventora.entity.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

	private static final String TEST_SECRET =
			"ZGV2LWV2ZW50b3JhLWp3dC1zZWNyZXQta2V5LTI1Ni1iaXRzLWxvbmctMjAyNi10ZXN0LWtleQ==";

	@Test
	void shouldGenerateAndValidateJwtTokenWithEmailAndRole() {
		JwtService jwtService = new JwtService(TEST_SECRET, 86400000L);
		User user = new User("Arjun Mehta", "arjun@example.com", "hashed", Role.USER);

		String token = jwtService.generateToken(user);

		assertThat(token).isNotBlank();
		assertThat(jwtService.extractEmail(token)).isEqualTo("arjun@example.com");
		assertThat(jwtService.extractRole(token)).isEqualTo("USER");
		assertThat(jwtService.isTokenValid(token, "arjun@example.com")).isTrue();
	}

	@Test
	void shouldRejectExpiredOrTamperedToken() {
		JwtService expiredJwtService = new JwtService(TEST_SECRET, -1000L);
		User user = new User("Arjun Mehta", "arjun@example.com", "hashed", Role.USER);
		String expiredToken = expiredJwtService.generateToken(user);

		JwtService jwtService = new JwtService(TEST_SECRET, 86400000L);
		assertThat(jwtService.isTokenValid(expiredToken, "arjun@example.com")).isFalse();
		assertThat(jwtService.isTokenValid("tampered.jwt.token", "arjun@example.com")).isFalse();
	}
}
