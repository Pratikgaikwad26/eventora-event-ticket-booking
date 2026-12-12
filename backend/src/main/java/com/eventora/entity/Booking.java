package com.eventora.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a ticket booking made by a user for a specific event.
 */
@Entity
@Table(name = "bookings")
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "event_id", nullable = false)
	private Event event;

	@Column(nullable = false)
	private Integer numberOfTickets;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal unitTicketPrice;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal totalPrice;

	@Column(nullable = false, updatable = false)
	private LocalDateTime bookingDateTime;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private BookingStatus status;

	public Booking() {
	}

	public Booking(User user, Event event, Integer numberOfTickets, BigDecimal unitTicketPrice, BigDecimal totalPrice) {
		this.user = user;
		this.event = event;
		this.numberOfTickets = numberOfTickets;
		this.unitTicketPrice = unitTicketPrice;
		this.totalPrice = totalPrice;
		this.status = BookingStatus.CONFIRMED;
	}

	@PrePersist
	protected void onCreate() {
		if (this.bookingDateTime == null) {
			this.bookingDateTime = LocalDateTime.now();
		}
		if (this.status == null) {
			this.status = BookingStatus.CONFIRMED;
		}
	}

	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public Event getEvent() {
		return event;
	}

	public Integer getNumberOfTickets() {
		return numberOfTickets;
	}

	public BigDecimal getUnitTicketPrice() {
		return unitTicketPrice;
	}

	public BigDecimal getTotalPrice() {
		return totalPrice;
	}

	public LocalDateTime getBookingDateTime() {
		return bookingDateTime;
	}

	public BookingStatus getStatus() {
		return status;
	}

	public void setStatus(BookingStatus status) {
		this.status = status;
	}
}
