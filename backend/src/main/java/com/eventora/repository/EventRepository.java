package com.eventora.repository;

import com.eventora.entity.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data-access repository for {@link Event} entities.
 */
public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

	boolean existsByEventCodeIgnoreCase(String eventCode);

	boolean existsByEventCodeIgnoreCaseAndIdNot(String eventCode, Long id);

	List<Event> findByEventDateTimeAfterOrderByEventDateTimeAsc(LocalDateTime now);

	List<Event> findAllByOrderByEventDateTimeAsc();

	/**
	 * Acquires a database row-level write lock (SELECT ... FOR UPDATE) to prevent concurrent overselling.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT e FROM Event e WHERE e.id = :id")
	Optional<Event> findByIdWithLock(@Param("id") Long id);
}
