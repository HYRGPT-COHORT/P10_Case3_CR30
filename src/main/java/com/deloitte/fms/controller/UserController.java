
package com.deloitte.fms.controller;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;

import com.deloitte.fms.constants.AppConstants;
import com.deloitte.fms.model.Flight;
import com.deloitte.fms.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

  private final UserService userService;
  private final JdbcTemplate jdbcTemplate;

  @Value("${sql.user.bookings}")
  private String userBookingsSql;

  @Value("${sql.user.ticket}")
  private String userTicketSql;

  @Value("${sql.user.ticketRowsByTable}")
  private String ticketRowsByTableSql;

  @Value("${sql.user.ticketRowsByTableFallback}")
  private String ticketRowsByTableFallbackSql;

  @Value("${sql.user.passengerRowsByTable}")
  private String passengerRowsByTableSql;

  @Value("${sql.user.selectBookingForCancel}")
  private String selectBookingForCancelSql;

  @Value("${sql.user.cancelBooking}")
  private String cancelBookingSql;

  @Value("${sql.user.cancelAllTicketsByTable}")
  private String cancelAllTicketsByTableSql;

  @Value("${sql.user.incrementAvailableSeatsByCount}")
  private String incrementAvailableSeatsByCountSql;

  @Value("${sql.user.selectBookingForSingleTicketCancel}")
  private String selectBookingForSingleTicketCancelSql;

  @Value("${sql.user.selectTicketStatusByTable}")
  private String selectTicketStatusByTableSql;

  @Value("${sql.user.cancelSingleTicketByTable}")
  private String cancelSingleTicketByTableSql;

  @Value("${sql.user.updateBookingAfterSingleTicketCancel}")
  private String updateBookingAfterSingleTicketCancelSql;

  @Value("${sql.user.incrementAvailableSeatsByOne}")
  private String incrementAvailableSeatsByOneSql;

  @Value("${sql.common.resolveTableName}")
  private String resolveTableNameSql;

  public UserController(UserService userService, JdbcTemplate jdbcTemplate) {
    this.userService = userService;
    this.jdbcTemplate = jdbcTemplate;
  }

  // Render user dashboard page.
  @GetMapping("/dashboard")
  public String dashboard() {
    return AppConstants.VIEW_USER_DASHBOARD;
  }

  // Load logged user bookings.
  @GetMapping("/bookings")
  public String myBookings(HttpSession session, Model model) {
    Long userId = getLoggedInUserId(session);
    if (userId == null) {
      return AppConstants.REDIRECT_AUTH_LOGIN;
    }

    model.addAttribute(AppConstants.SESSION_LOGGED_IN_USER_EMAIL,
        session.getAttribute(AppConstants.SESSION_LOGGED_IN_USER_EMAIL));

    try {
      List<Map<String, Object>> bookings = jdbcTemplate.queryForList(userBookingsSql, userId);
      model.addAttribute(AppConstants.ATTR_BOOKINGS, bookings);
    } catch (DataAccessException ex) {
      model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Unable to load bookings. " + ex.getMessage());
    }

    return AppConstants.VIEW_USER_BOOKINGS;
  }

  // Render detailed booking ticket.
  @GetMapping("/bookings/{bookingId}/ticket")
  public String viewTicket(@PathVariable("bookingId") long bookingId, HttpSession session, Model model,
      RedirectAttributes redirectAttributes) {
    Long userId = getLoggedInUserId(session);
    if (userId == null) {
      return AppConstants.REDIRECT_AUTH_LOGIN;
    }

    try {
      Map<String, Object> ticket = jdbcTemplate.queryForMap(userTicketSql, bookingId, userId);

      int seats = ((Number) ticket.get("seats")).intValue();
      List<Map<String, Object>> passengerTickets = new ArrayList<>();

        Number totalPriceNumber = (Number) ticket.get("totalPrice");
        BigDecimal totalPrice = totalPriceNumber == null
          ? BigDecimal.ZERO
          : BigDecimal.valueOf(totalPriceNumber.doubleValue());
        BigDecimal perPassengerPrice = seats > 0
          ? totalPrice.divide(BigDecimal.valueOf(seats), 2, RoundingMode.HALF_UP)
          : totalPrice;

      String ticketTable = resolveTableName("ticket");
      if (ticketTable != null) {
  		// Read passenger ticket rows.
        try {
          passengerTickets.addAll(jdbcTemplate.query(
              String.format(ticketRowsByTableSql, ticketTable),
              (rs, rowNum) -> {
                Map<String, Object> passenger = new LinkedHashMap<>();
                passenger.put("pnrNo", rs.getObject("pnr_no"));
                passenger.put("fullName", rs.getString("passenger_name"));
                passenger.put("age", rs.getObject("age"));
                passenger.put("gender", rs.getString("gender"));
                String seatNo = rs.getString("seat_no");
                passenger.put("seatNo", (seatNo == null || seatNo.trim().isEmpty()) ? "A" + (rowNum + 1) : seatNo);
                String passengerStatus = rs.getString("status");
                passenger.put("status", passengerStatus == null ? ticket.get("status") : passengerStatus);
                passenger.put("ticketPrice", perPassengerPrice);
                return passenger;
              },
              bookingId));
        } catch (DataAccessException schemaEx) {
          passengerTickets.addAll(jdbcTemplate.query(
              String.format(ticketRowsByTableFallbackSql, ticketTable),
              (rs, rowNum) -> {
                Map<String, Object> passenger = new LinkedHashMap<>();
                passenger.put("pnrNo", rs.getObject("pnr_no"));
                passenger.put("fullName", rs.getString("passenger_name"));
                passenger.put("age", rs.getObject("age"));
                passenger.put("gender", rs.getString("gender"));
                String seatNo = rs.getString("seat_no");
                passenger.put("seatNo", (seatNo == null || seatNo.trim().isEmpty()) ? "A" + (rowNum + 1) : seatNo);
                String passengerStatus = rs.getString("status");
                passenger.put("status", passengerStatus == null ? ticket.get("status") : passengerStatus);
                passenger.put("ticketPrice", perPassengerPrice);
                return passenger;
              },
              bookingId));
        }
      } else {
        String passengerTable = resolveTableName("passenger", "passengers");
        if (passengerTable != null) {
        passengerTickets.addAll(jdbcTemplate.query(
          String.format(passengerRowsByTableSql, passengerTable),
            (rs, rowNum) -> {
              Map<String, Object> passenger = new LinkedHashMap<>();
              passenger.put("pnrNo", null);
              passenger.put("fullName", rs.getString("full_name"));
              passenger.put("age", rs.getObject("age"));
              passenger.put("gender", rs.getString("gender"));
              passenger.put("seatNo", "A" + (rowNum + 1));
              passenger.put("status", ticket.get("status"));
              passenger.put("ticketPrice", perPassengerPrice);
              return passenger;
            },
            bookingId));
        }
      }

      while (passengerTickets.size() < seats) {
        int next = passengerTickets.size() + 1;
        Map<String, Object> placeholder = new LinkedHashMap<>();
        placeholder.put("pnrNo", null);
        placeholder.put("fullName", "Passenger " + next);
        placeholder.put("age", "-");
        placeholder.put("gender", "-");
        placeholder.put("seatNo", "A" + next);
        placeholder.put("status", ticket.get("status"));
        placeholder.put("ticketPrice", perPassengerPrice);
        passengerTickets.add(placeholder);
      }

      model.addAttribute(AppConstants.ATTR_TICKET, ticket);
      model.addAttribute(AppConstants.ATTR_PASSENGER_TICKETS, passengerTickets);
      return AppConstants.VIEW_TICKET;
    } catch (DataAccessException ex) {
      redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Unable to load ticket. " + ex.getMessage());
      return AppConstants.REDIRECT_USER_BOOKINGS;
    }
  }

  // Cancel whole booking record.
  @PostMapping("/bookings/{bookingId}/cancel")
  @Transactional
  public String cancelBooking(@PathVariable("bookingId") long bookingId, HttpSession session, RedirectAttributes redirectAttributes) {
    Long userId = getLoggedInUserId(session);
    if (userId == null) {
      return AppConstants.REDIRECT_AUTH_LOGIN;
    }

    try {
      Map<String, Object> booking = jdbcTemplate.queryForMap(
          selectBookingForCancelSql,
          bookingId,
          userId);

      String status = String.valueOf(booking.get("status"));
      if (!"CONFIRMED".equalsIgnoreCase(status)) {
        redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Booking is already cancelled.");
        return AppConstants.REDIRECT_USER_BOOKINGS;
      }

      int updated = jdbcTemplate.update(
          cancelBookingSql,
          bookingId,
          userId);

      if (updated > 0) {
        Number seats = (Number) booking.get("seats");
        Number flightInstanceId = (Number) booking.get("flight_instance_id");

        String ticketTable = resolveTableName("ticket");
        if (ticketTable != null) {
		  // Sync ticket status updates.
          jdbcTemplate.update(String.format(cancelAllTicketsByTableSql, ticketTable), bookingId);
        }

        jdbcTemplate.update(
            incrementAvailableSeatsByCountSql,
            seats.intValue(),
            flightInstanceId.longValue());
        redirectAttributes.addFlashAttribute(AppConstants.ATTR_SUCCESS_MESSAGE, "Booking cancelled successfully.");
      } else {
        redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Unable to cancel booking.");
      }
    } catch (DataAccessException ex) {
      redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE,
          "Unable to cancel booking. " + ex.getMessage());
    }

    return AppConstants.REDIRECT_USER_BOOKINGS;
  }

  // Cancel single passenger ticket.
  @PostMapping("/bookings/{bookingId}/tickets/{pnrNo}/cancel")
  @Transactional
  public String cancelSingleTicket(@PathVariable("bookingId") long bookingId,
      @PathVariable("pnrNo") long pnrNo,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    Long userId = getLoggedInUserId(session);
    if (userId == null) {
      return AppConstants.REDIRECT_AUTH_LOGIN;
    }

    String ticketTable = resolveTableName("ticket");
    if (ticketTable == null) {
      redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE,
          "Specific ticket cancellation is not available for the current schema.");
      return "redirect:/user/bookings/" + bookingId + "/ticket";
    }

    try {
      Map<String, Object> booking = jdbcTemplate.queryForMap(
          selectBookingForSingleTicketCancelSql,
          bookingId,
          userId);

      String bookingStatus = String.valueOf(booking.get("status"));
      if (!"CONFIRMED".equalsIgnoreCase(bookingStatus)) {
        redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE,
            "This booking is already cancelled.");
        return "redirect:/user/bookings/" + bookingId + "/ticket";
      }

      Map<String, Object> ticketRow = jdbcTemplate.queryForMap(
          String.format(selectTicketStatusByTableSql, ticketTable),
          bookingId,
          pnrNo);

      String ticketStatus = String.valueOf(ticketRow.get("status"));
      if (!"CONFIRMED".equalsIgnoreCase(ticketStatus)) {
        redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE,
            "Ticket is already cancelled.");
        return "redirect:/user/bookings/" + bookingId + "/ticket";
      }

      int updatedTicket = jdbcTemplate.update(
          String.format(cancelSingleTicketByTableSql, ticketTable),
          bookingId,
          pnrNo);

      if (updatedTicket == 0) {
        redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE,
            "Unable to cancel the selected ticket.");
        return "redirect:/user/bookings/" + bookingId + "/ticket";
      }

      int currentSeats = ((Number) booking.get("seats")).intValue();
      BigDecimal currentTotal = booking.get("total_price") == null
          ? BigDecimal.ZERO
          : BigDecimal.valueOf(((Number) booking.get("total_price")).doubleValue());

      BigDecimal perTicketPrice = currentSeats > 0
          ? currentTotal.divide(BigDecimal.valueOf(currentSeats), 2, RoundingMode.HALF_UP)
          : BigDecimal.ZERO;

      int newSeats = Math.max(currentSeats - 1, 0);
      BigDecimal newTotal = newSeats == 0
          ? BigDecimal.ZERO
          : currentTotal.subtract(perTicketPrice).max(BigDecimal.ZERO);
  		// Cancel booking when empty.
      String newBookingStatus = newSeats == 0 ? "CANCELLED" : "CONFIRMED";

      jdbcTemplate.update(
          updateBookingAfterSingleTicketCancelSql,
          newSeats,
          newTotal,
          newBookingStatus,
          bookingId,
          userId);

      Number flightInstanceId = (Number) booking.get("flight_instance_id");
      jdbcTemplate.update(
          incrementAvailableSeatsByOneSql,
          flightInstanceId.longValue());

      redirectAttributes.addFlashAttribute(AppConstants.ATTR_SUCCESS_MESSAGE,
          newSeats == 0 ? "Ticket cancelled. Booking is now cancelled." : "Ticket cancelled successfully.");
    } catch (DataAccessException ex) {
      redirectAttributes.addFlashAttribute(AppConstants.ATTR_ERROR_MESSAGE,
          "Unable to cancel ticket. " + ex.getMessage());
    }

    return "redirect:/user/bookings/" + bookingId + "/ticket";
  }

  // Search user-facing flight list.
  @GetMapping("/search-flights")
    public String searchFlights(@RequestParam(value = "source", required = false) String source,
      @RequestParam(value = "destination", required = false) String destination,
      @RequestParam(value = "date", required = false) String date,
      Model model) {

    if (source != null && destination != null && !source.trim().isEmpty() && !destination.trim().isEmpty()) {
      List<Flight> flights = userService.searchFlights(source, destination);
      model.addAttribute("flights", flights);
      model.addAttribute("source", source);
      model.addAttribute("destination", destination);
      model.addAttribute("date", date);
    }

    return AppConstants.VIEW_USER_SEARCH_FLIGHTS;
  }

  // Resolve logged in user.
  private Long getLoggedInUserId(HttpSession session) {
    Object userIdObj = session.getAttribute(AppConstants.SESSION_LOGGED_IN_USER_ID);
    if (userIdObj instanceof Long) {
      return (Long) userIdObj;
    }
    if (userIdObj instanceof Number) {
      return ((Number) userIdObj).longValue();
    }
    return null;
  }

  // Resolve existing table name.
  private String resolveTableName(String... preferredNames) {
    if (preferredNames == null || preferredNames.length == 0) {
      return null;
    }

    StringBuilder inClause = new StringBuilder();
    for (int i = 0; i < preferredNames.length; i++) {
      if (i > 0) {
        inClause.append(", ");
      }
      inClause.append("?");
    }

    String sql = String.format(resolveTableNameSql, inClause.toString());

    List<String> tables = jdbcTemplate.queryForList(sql, String.class, (Object[]) preferredNames);
    if (tables.isEmpty()) {
      return null;
    }

    for (String preferred : preferredNames) {
      for (String existing : tables) {
        if (preferred.equalsIgnoreCase(existing)) {
          return existing;
        }
      }
    }

    return tables.isEmpty() ? null : tables.get(0);
  }
}
