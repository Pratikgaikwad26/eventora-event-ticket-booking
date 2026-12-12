package com.eventora.auth;

import com.eventora.entity.Role;
import com.eventora.entity.User;
import com.eventora.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthRegistrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void shouldRegisterUserSuccessfullyWithUserRoleAndNoPasswordInResponse() throws Exception {
		Map<String, Object> request = Map.of(
				"name", "Aarav Sharma",
				"email", "aarav.sharma@example.com",
				"password", "StrongPass123!"
		);

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value("Aarav Sharma"))
				.andExpect(jsonPath("$.email").value("aarav.sharma@example.com"))
				.andExpect(jsonPath("$.role").value("USER"))
				.andExpect(jsonPath("$.password").doesNotExist());

		User savedUser = userRepository.findByEmail("aarav.sharma@example.com").orElseThrow();
		assertThat(savedUser.getRole()).isEqualTo(Role.USER);
	}

	@Test
	void shouldStorePasswordAsBCryptHashInDatabase() throws Exception {
		String rawPassword = "MySecretPassword99!";
		Map<String, Object> request = Map.of(
				"name", "Priya Verma",
				"email", "priya.verma@example.com",
				"password", rawPassword
		);

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated());

		User savedUser = userRepository.findByEmail("priya.verma@example.com").orElseThrow();
		assertThat(savedUser.getPassword()).isNotEqualTo(rawPassword);
		assertThat(savedUser.getPassword()).startsWith("$2");
		assertThat(passwordEncoder.matches(rawPassword, savedUser.getPassword())).isTrue();
	}

	@Test
	void shouldRejectDuplicateEmailRegistration() throws Exception {
		Map<String, Object> request = Map.of(
				"name", "Rohan Patel",
				"email", "rohan.patel@example.com",
				"password", "Password123!"
		);

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.message").isNotEmpty());
	}

	@Test
	void shouldRejectMissingRequiredRegistrationFields() throws Exception {
		Map<String, Object> invalidRequest = Map.of(
				"name", "",
				"email", "not-an-email",
				"password", "123"
		);

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(invalidRequest)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").isNotEmpty());
	}

	@Test
	void shouldIgnoreAdminRoleInRegistrationAndAssignUserRole() throws Exception {
		Map<String, Object> requestWithAdminRole = Map.of(
				"name", "Sneha Nair",
				"email", "sneha.nair@example.com",
				"password", "Password123!",
				"role", "ADMIN"
		);

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(requestWithAdminRole)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("USER"));

		User savedUser = userRepository.findByEmail("sneha.nair@example.com").orElseThrow();
		assertThat(savedUser.getRole()).isEqualTo(Role.USER);
	}
}
