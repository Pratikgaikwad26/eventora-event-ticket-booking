package com.eventora.config;

import com.eventora.entity.Role;
import com.eventora.entity.User;
import com.eventora.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds the initial ADMIN user from environment variables when the database has no matching admin yet.
 */
@Component
public class AdminSeeder implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String adminName;
	private final String adminEmail;
	private final String adminPassword;

	public AdminSeeder(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			@Value("${app.admin.name:Eventora Admin}") String adminName,
			@Value("${app.admin.email:admin@eventora.com}") String adminEmail,
			@Value("${app.admin.password:}") String adminPassword
	) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.adminName = adminName;
		this.adminEmail = adminEmail;
		this.adminPassword = adminPassword;
	}

	@Override
	public void run(String... args) {
		if (adminPassword == null || adminPassword.isBlank()) {
			log.warn("ADMIN_PASSWORD is not set; skipping initial admin user creation.");
			return;
		}

		String normalizedEmail = adminEmail.trim().toLowerCase();
		if (userRepository.existsByEmail(normalizedEmail)) {
			return;
		}

		User admin = new User(
				adminName.trim(),
				normalizedEmail,
				passwordEncoder.encode(adminPassword),
				Role.ADMIN
		);
		userRepository.save(admin);
		log.info("Seeded initial ADMIN account for {}", normalizedEmail);
	}
}
