package com.eventora.dto;

import java.util.List;

/**
 * Aggregated metrics and event list for the Admin Dashboard.
 */
public record AdminEventsSummaryResponse(
		long totalEvents,
		long upcomingEvents,
		long totalConfirmedBookings,
		long totalBookings,
		List<EventResponse> events
) {
}
