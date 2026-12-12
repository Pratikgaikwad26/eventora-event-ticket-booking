package com.eventora.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for booking tickets on an event.
 */
public record BookTicketRequest(
		@NotNull(message = "Ticket quantity is required")
		@Min(value = 1, message = "Ticket quantity must be at least 1")
		Integer tickets
) {
}
