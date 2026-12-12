package com.eventora.event;

import com.eventora.entity.Event;
import com.eventora.entity.EventCategory;
import com.eventora.repository.EventRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EventManagementTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private EventRepository eventRepository;

	@Value("${app.admin.email}")
	private String adminEmail;

	@Value("${app.admin.password}")
	private String adminPassword;

	private String adminToken;
	private String userToken;

	@BeforeEach
	void setUpTokens() throws Exception {
		adminToken = loginAndGetToken(adminEmail, adminPassword);

		Map<String, String> userRegister = Map.of(
				"name", "Event Tester",
				"email", "event.tester@example.com",
				"password", "Password123!"
		);
		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(userRegister)))
				.andExpect(status().isCreated());
		userToken = loginAndGetToken("event.tester@example.com", "Password123!");
	}

	@Test
	void shouldCreateEventSuccessfullyWhenAdmin() throws Exception {
		Map<String, Object> request = validEventPayload("EVT-CONF-101", "Java Developer Conference", 500, 100);

		mockMvc.perform(post("/api/events")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
        .andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.eventCode").value("EVT-CONF-101"))
				.andExpect(jsonPath("$.name").value("Java Developer Conference"))
				.andExpect(jsonPath("$.category").value("CONFERENCE"))
				.andExpect(jsonPath("$.availableSeats").value(100));
	}

	@Test
	void shouldRejectEventCreationForRegularUser() throws Exception {
		Map<String, Object> request = validEventPayload("EVT-USER-102", "Unauthorized Event", 250, 50);

		mockMvc.perform(post("/api/events")
						.header("Authorization", "Bearer " + userToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.status").value(403));
	}

	@Test
	void shouldRejectDuplicateEventCodeDuringCreation() throws Exception {
		saveEvent("EVT-DUP-001", "First Event", "Mumbai", EventCategory.CONCERT, 10, 300);

		Map<String, Object> duplicateRequest = validEventPayload("EVT-DUP-001", "Second Event", 400, 30);

		mockMvc.perform(post("/api/events")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(duplicateRequest)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.message").isNotEmpty());
	}

	@Test
	void shouldRejectDuplicateEventCodeDuringUpdate() throws Exception {
		Event first = saveEvent("EVT-UPD-001", "Event One", "Delhi", EventCategory.SPORTS, 15, 200);
		Event second = saveEvent("EVT-UPD-002", "Event Two", "Pune", EventCategory.THEATRE, 20, 400);

		Map<String, Object> updateWithExistingCode = validEventPayload(first.getEventCode(), "Updated Event Two", 450, 60);

		mockMvc.perform(put("/api/events/" + second.getId())
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(updateWithExistingCode)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void shouldUpdateEventSuccessfully() throws Exception {
		Event existing = saveEvent("EVT-EDIT-001", "Old Title", "Old Venue", EventCategory.CONCERT, 10, 500);
		Map<String, Object> updatePayload = validEventPayload("EVT-EDIT-001", "New Title", 750, 120);

		mockMvc.perform(put("/api/events/" + existing.getId())
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(updatePayload)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("New Title"))
				.andExpect(jsonPath("$.ticketPrice").value(750))
				.andExpect(jsonPath("$.availableSeats").value(120));
	}

	@Test
	void shouldDeleteEventWhenNoBookingsExist() throws Exception {
		Event existing = saveEvent("EVT-DEL-001", "Deletable Event", "Chennai", EventCategory.THEATRE, 10, 300);

		mockMvc.perform(delete("/api/events/" + existing.getId())
						.header("Authorization", "Bearer " + adminToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.message").isNotEmpty());

		assertThat(eventRepository.findById(existing.getId())).isEmpty();
	}

	@Test
	void shouldReturnNotFoundForNonExistentEvent() throws Exception {
		mockMvc.perform(put("/api/events/999999")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(validEventPayload("EVT-404", "Ghost Event", 100, 10))))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void shouldAddSeatsSuccessfullyWhenAdmin() throws Exception {
		Event existing = saveEvent("EVT-SEAT-001", "Seat Test Event", "Bengaluru", EventCategory.CONFERENCE, 10, 500);

		mockMvc.perform(post("/api/events/" + existing.getId() + "/add-seats")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(Map.of("seats", 50))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.availableSeats").value(100));
	}

	@Test
	void shouldRejectInvalidSeatQuantityWhenAddingSeats() throws Exception {
		Event existing = saveEvent("EVT-SEAT-002", "Seat Validation Event", "Hyderabad", EventCategory.SPORTS, 10, 500);

		mockMvc.perform(post("/api/events/" + existing.getId() + "/add-seats")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(Map.of("seats", 0))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));

		mockMvc.perform(post("/api/events/" + existing.getId() + "/add-seats")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(Map.of("seats", -10))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void shouldRejectPastEventCreation() throws Exception {
		Map<String, Object> pastPayload = Map.of(
				"eventCode", "EVT-PAST-001",
				"name", "Past Event",
				"description", "Already happened",
				"venue", "Mumbai",
				"category", "CONCERT",
				"eventDateTime", LocalDateTime.now().minusDays(2).toString(),
				"ticketPrice", 500,
				"availableSeats", 50
		);

		mockMvc.perform(post("/api/events")
						.header("Authorization", "Bearer " + adminToken)
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(pastPayload)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void shouldListOnlyUpcomingEventsForAuthenticatedUsers() throws Exception {
		Event past = new Event(
				"EVT-HIST-001",
				"Past Concert",
				"Past show",
				"Goa",
				EventCategory.CONCERT,
				LocalDateTime.now().minusDays(3),
				new BigDecimal("500.00"),
				20
		);
		eventRepository.save(past);
		saveEvent("EVT-FUT-001", "Upcoming Concert", "Mumbai", EventCategory.CONCERT, 5, 800);

		mockMvc.perform(get("/api/events")
						.header("Authorization", "Bearer " + userToken))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.eventCode == 'EVT-FUT-001')]").exists())
				.andExpect(jsonPath("$[?(@.eventCode == 'EVT-HIST-001')]").doesNotExist());
	}

	private Map<String, Object> validEventPayload(String code, String name, double price, int seats) {
		return Map.of(
				"eventCode", code,
				"name", name,
				"description", "An exciting live event.",
				"venue", "Bengaluru Convention Center",
				"category", "CONFERENCE",
				"eventDateTime", LocalDateTime.now().plusDays(14).withNano(0).toString(),
				"ticketPrice", price,
				"availableSeats", seats
		);
	}

	private Event saveEvent(String code, String name, String venue, EventCategory category, int daysAhead, double price) {
		Event event = new Event(
				code,
				name,
				"Event description",
				venue,
				category,
				LocalDateTime.now().plusDays(daysAhead).withNano(0),
				BigDecimal.valueOf(price),
				50
		);
		return eventRepository.save(event);
	}

	private String loginAndGetToken(String email, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
				.andExpect(status().isOk())
				.andReturn();
		JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
		return json.get("token").asText();
	}
}
