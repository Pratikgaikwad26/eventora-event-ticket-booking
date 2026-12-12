package com.eventora.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents an event that users can browse and book tickets for.
 */
@Entity
@Table(name = "events")
public class Event {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 50)
	private String eventCode;

	@Column(nullable = false, length = 150)
	private String name;

	@Column(nullable = false, length = 1000)
	private String description;

	@Column(nullable = false, length = 200)
	private String venue;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private EventCategory category;

	@Column(nullable = false)
	private LocalDateTime eventDateTime;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal ticketPrice;

	@Column(nullable = false)
	private Integer availableSeats;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	public Event() {
	}

	public Event(
			String eventCode,
			String name,
			String description,
			String venue,
			EventCategory category,
			LocalDateTime eventDateTime,
			BigDecimal ticketPrice,
			Integer availableSeats
	) {
		this.eventCode = eventCode;
		this.name = name;
		this.description = description;
		this.venue = venue;
		this.category = category;
		this.eventDateTime = eventDateTime;
		this.ticketPrice = ticketPrice;
		this.availableSeats = availableSeats;
	}

	@PrePersist
	protected void onCreate() {
		if (this.createdAt == null) {
			this.createdAt = LocalDateTime.now();
		}
	}

	public Long getId() {
		return id;
	}

	public String getEventCode() {
		return eventCode;
	}

	public void setEventCode(String eventCode) {
		this.eventCode = eventCode;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getVenue() {
		return venue;
	}

	public void setVenue(String venue) {
		this.venue = venue;
	}

	public EventCategory getCategory() {
		return category;
	}

	public void setCategory(EventCategory category) {
		this.category = category;
	}

	public LocalDateTime getEventDateTime() {
		return eventDateTime;
	}

	public void setEventDateTime(LocalDateTime eventDateTime) {
		this.eventDateTime = eventDateTime;
	}

	public BigDecimal getTicketPrice() {
		return ticketPrice;
	}

	public void setTicketPrice(BigDecimal ticketPrice) {
		this.ticketPrice = ticketPrice;
	}

	public Integer getAvailableSeats() {
		return availableSeats;
	}

	public void setAvailableSeats(Integer availableSeats) {
		this.availableSeats = availableSeats;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}
