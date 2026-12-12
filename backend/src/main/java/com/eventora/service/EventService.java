package com.eventora.service;

import com.eventora.dto.AdminEventsSummaryResponse;
import com.eventora.dto.EventRequest;
import com.eventora.dto.EventResponse;
import com.eventora.entity.BookingStatus;
import com.eventora.entity.Event;
import com.eventora.entity.EventCategory;
import com.eventora.exception.BadRequestException;
import com.eventora.exception.DuplicateResourceException;
import com.eventora.exception.ResourceNotFoundException;
import com.eventora.repository.BookingRepository;
import com.eventora.repository.EventRepository;
import com.eventora.repository.EventSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Contains business logic and validation for event management and search.
 */
@Service
public class EventService {

	private final EventRepository eventRepository;
	private final BookingRepository bookingRepository;

	public EventService(EventRepository eventRepository, BookingRepository bookingRepository) {
		this.eventRepository = eventRepository;
		this.bookingRepository = bookingRepository;
	}

	@Transactional
	public EventResponse createEvent(EventRequest request) {
		String normalizedCode = request.eventCode().trim().toUpperCase();
		if (eventRepository.existsByEventCodeIgnoreCase(normalizedCode)) {
			throw new DuplicateResourceException("An event with code '" + normalizedCode + "' already exists");
		}
		if (!request.eventDateTime().isAfter(LocalDateTime.now())) {
			throw new BadRequestException("Event date and time must be in the future");
		}

		Event event = new Event(
				normalizedCode,
				request.name().trim(),
				request.description().trim(),
				request.venue().trim(),
				request.category(),
				request.eventDateTime(),
				request.ticketPrice(),
				request.availableSeats()
		);

		return EventResponse.from(eventRepository.save(event));
	}

	@Transactional(readOnly = true)
	public List<EventResponse> getUpcomingEvents() {
		return eventRepository.findByEventDateTimeAfterOrderByEventDateTimeAsc(LocalDateTime.now())
				.stream()
				.map(EventResponse::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public AdminEventsSummaryResponse getAdminEventsSummary() {
		List<Event> allEvents = eventRepository.findAllByOrderByEventDateTimeAsc();
		LocalDateTime now = LocalDateTime.now();
		long upcomingCount = allEvents.stream()
				.filter(e -> e.getEventDateTime().isAfter(now))
				.count();
		long confirmedBookings = bookingRepository.countByStatus(BookingStatus.CONFIRMED);
		long totalBookings = bookingRepository.count();

		return new AdminEventsSummaryResponse(
				allEvents.size(),
				upcomingCount,
				confirmedBookings,
				totalBookings,
				allEvents.stream().map(EventResponse::from).toList()
		);
	}

	@Transactional(readOnly = true)
	public List<EventResponse> searchEvents(
			String name,
			String venue,
			EventCategory category,
			LocalDate startDate,
			LocalDate endDate,
			BigDecimal minPrice,
			BigDecimal maxPrice
	) {
		if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
			throw new BadRequestException("Start date cannot be after end date");
		}
		if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
			throw new BadRequestException("Minimum price cannot exceed maximum price");
		}

		return eventRepository.findAll(
						EventSpecification.withFilters(name, venue, category, startDate, endDate, minPrice, maxPrice)
				)
				.stream()
				.map(EventResponse::from)
				.toList();
	}

	@Transactional
	public EventResponse updateEvent(Long id, EventRequest request) {
		Event event = findEventOrThrow(id);
		String normalizedCode = request.eventCode().trim().toUpperCase();

		if (eventRepository.existsByEventCodeIgnoreCaseAndIdNot(normalizedCode, id)) {
			throw new DuplicateResourceException("An event with code '" + normalizedCode + "' already exists");
		}

		event.setEventCode(normalizedCode);
		event.setName(request.name().trim());
		event.setDescription(request.description().trim());
		event.setVenue(request.venue().trim());
		event.setCategory(request.category());
		event.setEventDateTime(request.eventDateTime());
		event.setTicketPrice(request.ticketPrice());
		event.setAvailableSeats(request.availableSeats());

		return EventResponse.from(eventRepository.save(event));
	}

	/**
	 * Deletes an event only if no bookings exist for it, preserving historical booking integrity.
	 */
	@Transactional
	public void deleteEvent(Long id) {
		Event event = findEventOrThrow(id);
		if (bookingRepository.existsByEventId(id)) {
			throw new BadRequestException(
					"Cannot delete this event because booking records exist. Historical booking integrity must be preserved."
			);
		}
		eventRepository.delete(event);
	}

	@Transactional
	public EventResponse addSeats(Long id, Integer seatsToAdd) {
		if (seatsToAdd == null || seatsToAdd < 1) {
			throw new BadRequestException("Seats to add must be at least 1");
		}
		Event event = findEventOrThrow(id);
		event.setAvailableSeats(event.getAvailableSeats() + seatsToAdd);
		return EventResponse.from(eventRepository.save(event));
	}

	private Event findEventOrThrow(Long id) {
		return eventRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
	}
}
