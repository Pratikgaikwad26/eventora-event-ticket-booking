package com.eventora.dto;

import com.eventora.entity.Event;
import com.eventora.entity.EventCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Public event response DTO returned to frontend clients.
 */
public record EventResponse(
		Long id,
		String eventCode,
		String name,
		String description,
		String venue,
		EventCategory category,
		LocalDateTime eventDateTime,
		BigDecimal ticketPrice,
		Integer availableSeats,
		LocalDateTime createdAt
) {
	public static EventResponse from(Event event) {
		return new EventResponse(
				event.getId(),
				event.getEventCode(),
				event.getName(),
				event.getDescription(),
				event.getVenue(),
				event.getCategory(),
				event.getEventDateTime(),
				event.getTicketPrice(),
				event.getAvailableSeats(),
				event.getCreatedAt()
		);
	}
}
