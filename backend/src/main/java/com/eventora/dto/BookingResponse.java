package com.eventora.dto;

import com.eventora.entity.Booking;
import com.eventora.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO representing a booking with snapshot pricing and event summary.
 */
public record BookingResponse(
		Long bookingId,
		Long eventId,
		String eventName,
		LocalDateTime eventDate,
		String venue,
		Integer numberOfTickets,
		BigDecimal unitTicketPrice,
		BigDecimal totalPrice,
		LocalDateTime bookingDate,
		BookingStatus status,
		boolean cancellable
) {
	public static BookingResponse from(Booking booking) {
		boolean canCancel = booking.getStatus() == BookingStatus.CONFIRMED
				&& booking.getEvent().getEventDateTime().isAfter(LocalDateTime.now());
		return new BookingResponse(
				booking.getId(),
				booking.getEvent().getId(),
				booking.getEvent().getName(),
				booking.getEvent().getEventDateTime(),
				booking.getEvent().getVenue(),
				booking.getNumberOfTickets(),
				booking.getUnitTicketPrice(),
				booking.getTotalPrice(),
				booking.getBookingDateTime(),
				booking.getStatus(),
				canCancel
		);
	}
}
