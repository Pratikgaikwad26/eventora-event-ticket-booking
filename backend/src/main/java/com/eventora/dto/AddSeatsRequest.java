package com.eventora.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for adding seats to an existing event.
 */
public record AddSeatsRequest(
		@NotNull(message = "Seat quantity is required")
		@Min(value = 1, message = "Seats to add must be at least 1")
		Integer seats
) {
}
