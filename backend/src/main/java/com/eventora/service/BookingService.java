
package com.eventora.service;

import com.eventora.dto.BookTicketRequest;
import com.eventora.dto.BookingResponse;
import com.eventora.entity.Booking;
import com.eventora.entity.BookingStatus;
import com.eventora.entity.Event;
import com.eventora.entity.User;
import com.eventora.exception.BadRequestException;
import com.eventora.exception.ResourceNotFoundException;
import com.eventora.repository.BookingRepository;
import com.eventora.repository.EventRepository;
import com.eventora.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            UserRepository userRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BookingResponse bookTickets(
            Long eventId,
            String userEmail,
            BookTicketRequest request
    ) {
        User user = findUser(userEmail);

        Event event = eventRepository.findByIdWithLock(eventId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found with id: " + eventId));

        if (!event.getEventDateTime().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("This event is no longer available for booking");
        }

        int tickets = request.tickets();

        if (event.getAvailableSeats() < tickets) {
            throw new BadRequestException("Not enough seats available");
        }

        BigDecimal unitPrice = event.getTicketPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(tickets));

        event.setAvailableSeats(event.getAvailableSeats() - tickets);

        Booking booking = new Booking(
                user,
                event,
                tickets,
                unitPrice,
                totalPrice
        );

        Booking savedBooking = bookingRepository.save(booking);

        return BookingResponse.from(savedBooking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(String userEmail) {
        User user = findUser(userEmail);

        return bookingRepository.findByUserIdWithEvent(user.getId())
                .stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String userEmail) {
        User user = findUser(userEmail);

        Booking booking = bookingRepository.findByIdWithDetailsAndLock(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You cannot cancel another user's booking");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("This booking is already cancelled");
        }

        Event event = eventRepository.findByIdWithLock(booking.getEvent().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        if (!event.getEventDateTime().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Bookings cannot be cancelled after the event starts");
        }

        event.setAvailableSeats(
                event.getAvailableSeats() + booking.getNumberOfTickets()
        );

        booking.setStatus(BookingStatus.CANCELLED);

        return BookingResponse.from(booking);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }
}
