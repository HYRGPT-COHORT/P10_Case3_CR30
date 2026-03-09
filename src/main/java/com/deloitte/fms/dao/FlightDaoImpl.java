package com.deloitte.fms.dao;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.deloitte.fms.model.Flight;

@Repository
public class FlightDaoImpl implements FlightDao {
    @Value("${sql.flight.insert}")
    private String insertFlight;

    @Value("${sql.flight.findById}")
    private String findByIdSql;

    @Value("${sql.flight.findByFlightNumber}")
    private String findByFlightNumberSql;

    @Value("${sql.flight.findAll}")
    private String findAllSql;

    @Value("${sql.flight.findBySourceAndDestination}")
    private String findBySourceAndDestinationSql;

    @Value("${sql.flight.update}")
    private String updateFlightSql;

    @Value("${sql.flight.deleteById}")
    private String deleteByIdSql;

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Flight> flightRowMapper = (resultSet, rowNum) -> {
        Flight flight = new Flight();
        flight.setFlightId(resultSet.getLong("flight_id"));
        flight.setFlightNumber(resultSet.getString("flight_number"));
        flight.setSource(resultSet.getString("source"));
        flight.setDestination(resultSet.getString("destination"));
        flight.setDepartureTime(resultSet.getString("departure_time"));
        flight.setArrivalTime(resultSet.getString("arrival_time"));
        flight.setCapacity(resultSet.getInt("capacity"));
        flight.setPricePerSeat(resultSet.getDouble("price_per_seat"));
        return flight;
    };

    public FlightDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int save(Flight flight) {
        return jdbcTemplate.update(
            insertFlight,
                flight.getFlightNumber(),
                flight.getSource(),
                flight.getDestination(),
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                flight.getCapacity(),
                flight.getPricePerSeat());
    }

    @Override
    public Optional<Flight> findById(long flightId) {
        List<Flight> flights = jdbcTemplate.query(findByIdSql, flightRowMapper, flightId);
        return flights.stream().findFirst();
    }

    @Override
    public Optional<Flight> findByFlightNumber(String flightNumber) {
        List<Flight> flights = jdbcTemplate.query(findByFlightNumberSql, flightRowMapper, flightNumber);
        return flights.stream().findFirst();
    }

    @Override
    public List<Flight> findAll() {
        return jdbcTemplate.query(findAllSql, flightRowMapper);
    }

    @Override
    public List<Flight> findBySourceAndDestination(String source, String destination) {
        return jdbcTemplate.query(findBySourceAndDestinationSql, flightRowMapper, source, destination);
    }

    @Override
    public int update(Flight flight) {
        return jdbcTemplate.update(
            updateFlightSql,
                flight.getFlightNumber(),
                flight.getSource(),
                flight.getDestination(),
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                flight.getCapacity(),
                flight.getPricePerSeat(),
                flight.getFlightId());
    }

    @Override
    public int deleteById(long flightId) {
        return jdbcTemplate.update(deleteByIdSql, flightId);
    }
}
