package com.deloitte.fms.controller;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.deloitte.fms.constants.AppConstants;
import com.deloitte.fms.model.Flight;
import com.deloitte.fms.service.FlightService;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private final FlightService flightService;
	private final JdbcTemplate jdbcTemplate;

	@Value("${sql.admin.detectBookingTableExists}")
	private String detectBookingTableExistsSql;

	@Value("${sql.admin.getTableColumns}")
	private String getTableColumnsSql;

	@Value("${sql.admin.analytics.base}")
	private String analyticsBaseSql;

	@Value("${sql.admin.analytics.upcomingFilter}")
	private String analyticsUpcomingFilterSql;

	@Value("${sql.admin.analytics.completedFilter}")
	private String analyticsCompletedFilterSql;

	@Value("${sql.admin.analytics.groupBy}")
	private String analyticsGroupBySql;

	@Value("${sql.admin.analytics.orderByUpcoming}")
	private String analyticsOrderByUpcomingSql;

	@Value("${sql.admin.analytics.orderByCompleted}")
	private String analyticsOrderByCompletedSql;

	public AdminController(FlightService flightService, JdbcTemplate jdbcTemplate) {
		this.flightService = flightService;
		this.jdbcTemplate = jdbcTemplate;
	}

	// Render admin dashboard page.
	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		return AppConstants.VIEW_ADMIN_DASHBOARD;
	}

	// Render add flight form.
	@GetMapping("/flights/add")
	public String addFlightPage(Model model) {
		if (!model.containsAttribute("flightForm")) {
			Flight flight = new Flight();
			flight.setCapacity(20);
			model.addAttribute("flightForm", flight);
		}
		return AppConstants.VIEW_ADD_FLIGHT;
	}

	// Load grouped flight journeys.
	@GetMapping("/flights/view")
	public String viewFlights(Model model) {
		model.addAttribute(AppConstants.ATTR_CURRENT_DATE, LocalDate.now());
		try {
			String bookingTable = detectBookingTable();
			if (bookingTable == null) {
				model.addAttribute(AppConstants.ATTR_UPCOMING_JOURNEYS, Collections.emptyList());
				model.addAttribute(AppConstants.ATTR_COMPLETED_JOURNEYS, Collections.emptyList());
				model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE, "No booking table found. Expected 'booking' or 'bookings'.");
				return AppConstants.VIEW_FLIGHTS;
			}

			Set<String> bookingColumns = getTableColumns(bookingTable);
			String journeyDateCol = resolveColumn(bookingColumns,
					"journey_date", "booking_date", "travel_date", "date_of_journey", "flight_date", "travel_on", "journey_on");
			String flightIdCol = resolveColumn(bookingColumns, "flight_id");
			String flightInstanceIdCol = resolveColumn(bookingColumns, "flight_instance_id");
			String flightNumberCol = resolveColumn(bookingColumns, "flight_number", "flight_no");
			String bookingIdCol = resolveColumn(bookingColumns, "booking_id", "id");
			String passengerCountCol = resolveColumn(bookingColumns,
					"passenger_count", "total_passengers", "seats", "seats_booked", "seat_count", "no_of_passengers");
			String totalPriceCol = resolveColumn(bookingColumns, "total_price", "total_fare", "fare", "amount");

			if (journeyDateCol == null) {
				model.addAttribute(AppConstants.ATTR_UPCOMING_JOURNEYS, Collections.emptyList());
				model.addAttribute(AppConstants.ATTR_COMPLETED_JOURNEYS, Collections.emptyList());
				model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE,
						"Journey date column not found in " + bookingTable + " table.");
				return AppConstants.VIEW_FLIGHTS;
			}

			String joinClause;
			if (flightInstanceIdCol != null) {
				joinClause = "JOIN flight_instance fi ON b.`" + flightInstanceIdCol + "` = fi.flight_instance_id "
						+ "JOIN flight f ON fi.flight_id = f.flight_id";
			} else if (flightIdCol != null) {
				joinClause = "JOIN flight f ON b.`" + flightIdCol + "` = f.flight_id";
			} else if (flightNumberCol != null) {
				joinClause = "JOIN flight f ON b.`" + flightNumberCol + "` = f.flight_number";
			} else {
				model.addAttribute(AppConstants.ATTR_UPCOMING_JOURNEYS, Collections.emptyList());
				model.addAttribute(AppConstants.ATTR_COMPLETED_JOURNEYS, Collections.emptyList());
				model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE,
						"No flight reference column found in " + bookingTable + " table.");
				return AppConstants.VIEW_FLIGHTS;
			}

			String totalPassengersExpr;
			if (passengerCountCol != null) {
				totalPassengersExpr = "SUM(COALESCE(b.`" + passengerCountCol + "`, 1))";
			} else {
				totalPassengersExpr = "COUNT(*)";
			}

			String totalBookingsExpr;
			if (bookingIdCol != null) {
				totalBookingsExpr = "COUNT(DISTINCT b.`" + bookingIdCol + "`)";
			} else {
				totalBookingsExpr = "COUNT(*)";
			}

			String totalRevenueExpr;
			if (totalPriceCol != null) {
				totalRevenueExpr = "SUM(COALESCE(b.`" + totalPriceCol + "`, 0))";
			} else if (passengerCountCol != null) {
				totalRevenueExpr = "SUM(COALESCE(b.`" + passengerCountCol + "`, 1) * f.price_per_seat)";
			} else {
				totalRevenueExpr = "SUM(f.price_per_seat)";
			}

			String baseSql = String.format(
					analyticsBaseSql,
					journeyDateCol,
					totalPassengersExpr,
					totalBookingsExpr,
					totalRevenueExpr,
					journeyDateCol,
					bookingTable,
					joinClause);

			String groupBySql = String.format(analyticsGroupBySql, journeyDateCol);
			String upcomingSql = String.join(" ",
					baseSql,
					String.format(analyticsUpcomingFilterSql, journeyDateCol).trim(),
					groupBySql.trim(),
					String.format(analyticsOrderByUpcomingSql, journeyDateCol).trim());
			String completedSql = String.join(" ",
					baseSql,
					String.format(analyticsCompletedFilterSql, journeyDateCol).trim(),
					groupBySql.trim(),
					String.format(analyticsOrderByCompletedSql, journeyDateCol).trim());

			List<Map<String, Object>> upcomingJourneys = jdbcTemplate.queryForList(upcomingSql);
			List<Map<String, Object>> completedJourneys = jdbcTemplate.queryForList(completedSql);

			model.addAttribute(AppConstants.ATTR_UPCOMING_JOURNEYS, upcomingJourneys);
			model.addAttribute(AppConstants.ATTR_COMPLETED_JOURNEYS, completedJourneys);
		} catch (DataAccessException ex) {
			model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Unable to load flights. " + ex.getMessage());
			model.addAttribute(AppConstants.ATTR_UPCOMING_JOURNEYS, Collections.emptyList());
			model.addAttribute(AppConstants.ATTR_COMPLETED_JOURNEYS, Collections.emptyList());
		}
		return AppConstants.VIEW_FLIGHTS;
	}

	// Detect active booking table.
	private String detectBookingTable() {
		String bestTable = null;
		int bestScore = -1;

		for (String table : Arrays.asList("booking", "bookings")) {
			Integer count = jdbcTemplate.queryForObject(
					detectBookingTableExistsSql,
					Integer.class,
					table);
			if (count == null || count == 0) {
				continue;
			}

			Set<String> cols = getTableColumns(table);
			boolean hasJourney = hasAnyColumn(cols, "journey_date", "booking_date", "travel_date", "date_of_journey",
					"flight_date", "travel_on", "journey_on");
			boolean hasFlightRef = hasAnyColumn(cols, "flight_instance_id", "flight_id", "flight_number", "flight_no");

			int score = 0;
			if (hasJourney) {
				score += 2;
			}
			if (hasFlightRef) {
				score += 2;
			}

			if (score > bestScore) {
				bestScore = score;
				bestTable = table;
			}
		}

		return bestTable;
	}

	// Check candidate column names.
	private boolean hasAnyColumn(Set<String> existingCols, String... candidates) {
		for (String candidate : candidates) {
			if (existingCols.contains(candidate.toLowerCase(Locale.ROOT))) {
				return true;
			}
		}
		return false;
	}

	// Fetch table column names.
	private Set<String> getTableColumns(String tableName) {
		List<String> columns = jdbcTemplate.queryForList(
				getTableColumnsSql,
				String.class,
				tableName);
		Set<String> normalized = new HashSet<>();
		for (String col : columns) {
			if (col != null) {
				normalized.add(col.toLowerCase(Locale.ROOT));
			}
		}
		return normalized;
	}

	// Resolve first existing column.
	private String resolveColumn(Set<String> existingCols, String... candidates) {
		for (String candidate : candidates) {
			if (existingCols.contains(candidate.toLowerCase(Locale.ROOT))) {
				return candidate;
			}
		}
		return null;
	}

	// Persist new flight details.
	@PostMapping("/flights/add")
	public String addFlight(@ModelAttribute("flightForm") Flight flight, RedirectAttributes redirectAttributes) {
		try {
			if (flight.getCapacity() <= 0) {
				flight.setCapacity(20);
			}

			if (flightService.existsByFlightNumber(flight.getFlightNumber())) {
				redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Flight number already exists.");
				return "redirect:/admin/flights/add";
			}

			int rows = flightService.saveFlight(flight);
			if (rows > 0) {
				redirectAttributes.addFlashAttribute(AppConstants.ATTR_SUCCESS_MESSAGE, "Flight added successfully.");
			} else {
				redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Failed to add flight.");
			}
		} catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE, ex.getMessage());
			return "redirect:/admin/flights/add";
		} catch (DataAccessException ex) {
			redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE,
					"Unable to add flight. " + ex.getMessage());
		}
		return AppConstants.REDIRECT_ADMIN_FLIGHTS_VIEW;
	}

}
