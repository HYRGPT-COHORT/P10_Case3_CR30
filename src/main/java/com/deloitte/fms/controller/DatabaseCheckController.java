package com.deloitte.fms.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/db")
public class DatabaseCheckController {
//its for the check that database is connected or not and also to check the 
// number of users in the database

	private final JdbcTemplate jdbcTemplate;

	@Value("${sql.db.health.ping}")
	private String healthPingSql;

	@Value("${sql.db.health.usersCount}")
	private String healthUsersCountSql;

	@Value("${sql.db.ticketCheck.bookingCount}")
	private String ticketCheckBookingCountSql;

	@Value("${sql.db.ticketCheck.ticketCount}")
	private String ticketCheckTicketCountSql;

	@Value("${sql.db.ticketCheck.ticketRows}")
	private String ticketCheckTicketRowsSql;

	public DatabaseCheckController(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// Check database health quickly.
	@GetMapping("/health")
	public Map<String, Object> health() {
		Map<String, Object> response = new LinkedHashMap<>();
		try {
			Integer one = jdbcTemplate.queryForObject(healthPingSql, Integer.class);
			Integer usersCount = jdbcTemplate.queryForObject(healthUsersCountSql, Integer.class);
			response.put("status", "UP");
			response.put("dbPing", one);
			response.put("usersCount", usersCount);
		} catch (Exception ex) {
			response.put("status", "DOWN");
			response.put("error", ex.getMessage());
		}
		return response;
	}

	// Inspect tickets for booking.
	@GetMapping("/ticket-check")
	public Map<String, Object> ticketCheck(@RequestParam("bookingId") long bookingId) {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("bookingId", bookingId);

		try {
			Integer bookingCount = jdbcTemplate.queryForObject(
					ticketCheckBookingCountSql,
					Integer.class,
					bookingId);
			response.put("bookingExists", bookingCount != null && bookingCount > 0);

			Integer ticketCount = jdbcTemplate.queryForObject(
					ticketCheckTicketCountSql,
					Integer.class,
					bookingId);
			response.put("ticketRows", ticketCount == null ? 0 : ticketCount);

			List<Map<String, Object>> ticketRows = jdbcTemplate.queryForList(
					ticketCheckTicketRowsSql,
					bookingId);
			response.put("tickets", ticketRows);
			response.put("status", "OK");
		} catch (Exception ex) {
			response.put("status", "ERROR");
			response.put("error", ex.getMessage());
		}

		return response;
	}

}
