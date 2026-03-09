package com.deloitte.fms.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.deloitte.fms.controller.form.PassengerForm;
import com.deloitte.fms.model.BookingDraft;
import com.deloitte.fms.service.BookingService;

@Service
public class BookingServiceImpl implements BookingService {

    private final JdbcTemplate jdbcTemplate;

    @Value("${sql.booking.getFlight}")
    private String getFlightSql;

    @Value("${sql.booking.getAvailableSeatsByInstance}")
    private String getAvailableSeatsByInstanceSql;

    @Value("${sql.booking.decrementAvailableSeats}")
    private String decrementAvailableSeatsSql;

    @Value("${sql.booking.insertBooking}")
    private String insertBookingSql;

    @Value("${sql.booking.getBookingTicket}")
    private String getBookingTicketSql;

    @Value("${sql.booking.findFlightInstanceIds}")
    private String findFlightInstanceIdsSql;

    @Value("${sql.booking.insertFlightInstance}")
    private String insertFlightInstanceSql;

    @Value("${sql.booking.findLatestFlightInstanceId}")
    private String findLatestFlightInstanceIdSql;

    @Value("${sql.booking.insertTicketByTable}")
    private String insertTicketByTableSql;

    @Value("${sql.booking.insertPassengerByTable}")
    private String insertPassengerByTableSql;

    @Value("${sql.common.resolveTableName}")
    private String resolveTableNameSql;

    public BookingServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Fetch selected flight details.
    @Override
    public Map<String, Object> getFlight(long flightId) {
        return jdbcTemplate.queryForMap(getFlightSql, flightId);
    }

    // Validate and prepare draft.
    @Override
    @Transactional
    public BookingDraft prepareDraft(long userId, long flightId, LocalDate journeyDate, int passengers) {
        Map<String, Object> flight = getFlight(flightId);
        long flightInstanceId = findOrCreateFlightInstance(flightId, journeyDate, ((Number) flight.get("capacity")).intValue());

        Integer available = jdbcTemplate.queryForObject(
            getAvailableSeatsByInstanceSql,
                Integer.class,
                flightInstanceId);

        if (available == null || available < passengers) {
            throw new IllegalStateException("Seats unavailable. Available seats: " + (available == null ? 0 : available));
        }

        double pricePerSeat = ((Number) flight.get("price_per_seat")).doubleValue();

        BookingDraft draft = new BookingDraft();
        draft.setUserId(userId);
        draft.setFlightId(flightId);
        draft.setFlightInstanceId(flightInstanceId);
        draft.setJourneyDate(journeyDate);
        draft.setPassengerCount(passengers);
        draft.setFlightNumber(String.valueOf(flight.get("flight_number")));
        draft.setTotalPrice(pricePerSeat * passengers);
        return draft;
    }

    // Complete booking transaction safely.
    @Override
    @Transactional
    public long completeBooking(BookingDraft draft, List<PassengerForm> passengers) {
        if (passengers == null || passengers.isEmpty() || passengers.size() != draft.getPassengerCount()) {
            throw new IllegalStateException("Passenger details are incomplete. Please add all passengers before booking.");
        }

        int updated = jdbcTemplate.update(
            decrementAvailableSeatsSql,
                draft.getPassengerCount(),
                draft.getFlightInstanceId(),
                draft.getPassengerCount());

        if (updated == 0) {
            throw new IllegalStateException("Booking failed. Seats are no longer available.");
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            java.sql.PreparedStatement ps = connection.prepareStatement(
                    insertBookingSql,
                    new String[] { "booking_id" });
            ps.setLong(1, draft.getUserId());
            ps.setLong(2, draft.getFlightInstanceId());
            ps.setDate(3, java.sql.Date.valueOf(draft.getJourneyDate()));
            ps.setInt(4, draft.getPassengerCount());
            ps.setDouble(5, draft.getTotalPrice());
            return ps;
        }, keyHolder);

        Number bookingIdNum = keyHolder.getKey();
        if (bookingIdNum == null) {
            throw new IllegalStateException("Booking saved but booking id was not returned.");
        }
        long bookingId = bookingIdNum.longValue();

        int insertedPassengerRows = savePassengerDetails(bookingId, passengers);
        if (insertedPassengerRows != passengers.size()) {
            throw new IllegalStateException("Booking failed while saving ticket holder details.");
        }

        return bookingId;
    }

    // Fetch booking ticket summary.
    @Override
    public Map<String, Object> getBookingTicket(long bookingId, long userId) {
        return jdbcTemplate.queryForMap(getBookingTicketSql, bookingId, userId);
    }

    // Find or create instance.
    private long findOrCreateFlightInstance(long flightId, LocalDate journeyDate, int defaultCapacity) {
        List<Long> ids = jdbcTemplate.query(
            findFlightInstanceIdsSql,
                (rs, rowNum) -> rs.getLong("flight_instance_id"),
                flightId,
                java.sql.Date.valueOf(journeyDate));

        if (!ids.isEmpty()) {
            return ids.get(0);
        }

        jdbcTemplate.update(
            insertFlightInstanceSql,
                flightId,
                java.sql.Date.valueOf(journeyDate),
                defaultCapacity);

        Long flightInstanceId = jdbcTemplate.queryForObject(
            findLatestFlightInstanceIdSql,
                Long.class,
                flightId,
                java.sql.Date.valueOf(journeyDate));
        if (flightInstanceId == null) {
            throw new IllegalStateException("Failed to create flight instance for booking");
        }
        return flightInstanceId;
    }

    // Save passenger ticket rows.
    private int savePassengerDetails(long bookingId, List<PassengerForm> passengers) {
        String ticketTable = resolveTableName("ticket");
        if (ticketTable != null) {
            int inserted = 0;
            for (int i = 0; i < passengers.size(); i++) {
                PassengerForm passenger = passengers.get(i);
                String seatNo = "A" + (i + 1);
                inserted += jdbcTemplate.update(
                    String.format(insertTicketByTableSql, ticketTable),
                        bookingId,
                        passenger.getFullName(),
                        passenger.getGender(),
                        passenger.getAge(),
                        seatNo);
            }
            return inserted;
        }

        String passengerTable = resolveTableName("passenger", "passengers");
        if (passengerTable == null) {
            throw new IllegalStateException("No passenger storage table found. Expected 'ticket' or 'passenger(s)'.");
        }

        int inserted = 0;
        for (PassengerForm passenger : passengers) {
            inserted += jdbcTemplate.update(
                    String.format(insertPassengerByTableSql, passengerTable),
                    bookingId,
                    passenger.getFullName(),
                    passenger.getAge(),
                    passenger.getGender());
        }
        return inserted;
    }

    // Resolve available table name.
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
