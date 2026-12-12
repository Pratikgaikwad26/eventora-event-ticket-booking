package com.eventora.auth;

import com.eventora.entity.Role;
import com.eventora.entity.User;
import com.eventora.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthLoginAndSecurityTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private UserRepository userRepository;

	@Value("${app.admin.email}")
	private String adminEmail;

	@Value("${app.admin.password}")
	private String adminPassword;

	@Test
	void shouldLoginSuccessfullyAndReturnJwtTokenWithoutPassword() throws Exception {
		registerUser("Kavya Joshi", "kavya.joshi@example.com", "Password123!");

		Map<String, String> loginRequest = Map.of(
				"email", "kavya.joshi@example.com",
				"password", "Password123!"
		);

		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.user.email").value("kavya.joshi@example.com"))
				.andExpect(jsonPath("$.user.role").value("USER"))
				.andExpect(jsonPath("$.user.password").doesNotExist())
				.andReturn();

		JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
		assertThat(json.get("token").asText().split("\\.")).hasSize(3);
	}

	@Test
	void shouldRejectLoginWithInvalidPassword() throws Exception {
		registerUser("Vikram Rao", "vikram.rao@example.com", "CorrectPass123!");

		Map<String, String> loginRequest = Map.of(
				"email", "vikram.rao@example.com",
				"password", "WrongPass123!"
		);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest)))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.message").isNotEmpty());
	}

	@Test
	void shouldRejectLoginWithNonExistentEmail() throws Exception {
		Map<String, String> loginRequest = Map.of(
				"email", "nobody@example.com",
				"password", "AnyPass123!"
		);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest)))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.message").isNotEmpty());
	}

	@Test
	void shouldSeedInitialAdminAndAllowAdminLogin() throws Exception {
		User admin = userRepository.findByEmail(adminEmail.toLowerCase()).orElseThrow();
		assertThat(admin.getRole()).isEqualTo(Role.ADMIN);

		Map<String, String> loginRequest = Map.of(
				"email", adminEmail,
				"password", adminPassword
		);

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.user.role").value("ADMIN"));
	}

	@Test
	void shouldRejectProtectedEndpointWithoutTokenAndAllowWithValidJwt() throws Exception {
		// Without token -> 401 Unauthorized
		mockMvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));

		// With tampered token -> 401 Unauthorized
		mockMvc.perform(get("/api/auth/me")
						.header("Authorization", "Bearer invalid.jwt.token"))
				.andExpect(status().isUnauthorized());

		// Register & login to get real JWT
		registerUser("Meera Iyer", "meera.iyer@example.com", "Password123!");
		String token = loginAndGetToken("meera.iyer@example.com", "Password123!");

		// With valid JWT -> 200 OK
		mockMvc.perform(get("/api/auth/me")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("meera.iyer@example.com"))
				.andExpect(jsonPath("$.role").value("USER"))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	private void registerUser(String name, String email, String password) throws Exception {
		Map<String, String> registerRequest = Map.of(
				"name", name,
				"email", email,
				"password", password
		);
		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(registerRequest)))
				.andExpect(status().isCreated());
	}

	private String loginAndGetToken(String email, String password) throws Exception {
		Map<String, String> loginRequest = Map.of("email", email, "password", password);
		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(loginRequest)))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
		return json.get("token").asText();
	}
}
