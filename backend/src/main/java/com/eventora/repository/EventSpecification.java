package com.eventora.repository;

import com.eventora.entity.Event;
import com.eventora.entity.EventCategory;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds dynamic JPA Specifications for searching and filtering events.
 */
public final class EventSpecification {

	private EventSpecification() {
	}

	public static Specification<Event> withFilters(
			String name,
			String venue,
			EventCategory category,
			LocalDate startDate,
			LocalDate endDate,
			BigDecimal minPrice,
			BigDecimal maxPrice
	) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (name != null && !name.isBlank()) {
				predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%"));
			}
			if (venue != null && !venue.isBlank()) {
				predicates.add(cb.like(cb.lower(root.get("venue")), "%" + venue.trim().toLowerCase() + "%"));
			}
			if (category != null) {
				predicates.add(cb.equal(root.get("category"), category));
			}
			if (startDate != null) {
				LocalDateTime startOfDay = startDate.atStartOfDay();
				predicates.add(cb.greaterThanOrEqualTo(root.get("eventDateTime"), startOfDay));
			}
			if (endDate != null) {
				LocalDateTime endOfDay = endDate.atTime(LocalTime.MAX);
				predicates.add(cb.lessThanOrEqualTo(root.get("eventDateTime"), endOfDay));
			}
			if (minPrice != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("ticketPrice"), minPrice));
			}
			if (maxPrice != null) {
				predicates.add(cb.lessThanOrEqualTo(root.get("ticketPrice"), maxPrice));
			}

			query.orderBy(cb.asc(root.get("eventDateTime")));
			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}
}
