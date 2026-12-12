package com.eventora.dto;

import com.eventora.entity.EventCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request payload used by ADMIN users to create or update an event.
 */
public record EventRequest(
		@NotBlank(message = "Event code is required")
		@Size(max = 50, message = "Event code must not exceed 50 characters")
		String eventCode,

		@NotBlank(message = "Event name is required")
		@Size(max = 150, message = "Event name must not exceed 150 characters")
		String name,

		@NotBlank(message = "Description is required")
		@Size(max = 1000, message = "Description must not exceed 1000 characters")
		String description,

		@NotBlank(message = "Venue is required")
		@Size(max = 200, message = "Venue must not exceed 200 characters")
		String venue,

		@NotNull(message = "Category is required")
		EventCategory category,

		@NotNull(message = "Event date and time is required")
		@Future(message = "Event date and time must be in the future")
		LocalDateTime eventDateTime,

		@NotNull(message = "Ticket price is required")
		@DecimalMin(value = "0.00", message = "Ticket price cannot be negative")
		BigDecimal ticketPrice,

		@NotNull(message = "Available seats is required")
		@Min(value = 1, message = "Available seats must be at least 1")
		Integer availableSeats
) {
}
