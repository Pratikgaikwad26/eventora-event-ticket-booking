
package com.eventora.controller;

import com.eventora.dto.BookTicketRequest;
import com.eventora.dto.BookingResponse;
import com.eventora.service.BookingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Book tickets for an event
    @PostMapping("/events/{eventId}")
    public ResponseEntity<BookingResponse> bookTickets(
            @PathVariable Long eventId,
            @Valid @RequestBody BookTicketRequest request,
            Authentication authentication
    ) {
        BookingResponse response = bookingService.bookTickets(
                eventId,
                authentication.getName(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get bookings of the logged-in user
    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                bookingService.getMyBookings(authentication.getName())
        );
    }

    // Cancel a booking
    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long bookingId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                bookingService.cancelBooking(
                        bookingId,
                        authentication.getName()
                )
        );
    }
}
