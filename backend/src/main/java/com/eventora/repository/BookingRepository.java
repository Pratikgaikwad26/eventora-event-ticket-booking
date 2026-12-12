package com.eventora.repository;

import com.eventora.entity.Booking;
import com.eventora.entity.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Data-access repository for {@link Booking} entities.
 */
public interface BookingRepository extends JpaRepository<Booking, Long> {

	boolean existsByEventId(Long eventId);

	long countByStatus(BookingStatus status);

	@Query("""
			SELECT b FROM Booking b
			JOIN FETCH b.event
			WHERE b.user.id = :userId
			ORDER BY b.bookingDateTime DESC
			""")
	List<Booking> findByUserIdWithEvent(@Param("userId") Long userId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT b FROM Booking b
			JOIN FETCH b.event
			JOIN FETCH b.user
			WHERE b.id = :id
			""")
	Optional<Booking> findByIdWithDetailsAndLock(@Param("id") Long id);
}
