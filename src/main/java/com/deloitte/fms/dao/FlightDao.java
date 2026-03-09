package com.deloitte.fms.dao;

import java.util.List;
import java.util.Optional;

import com.deloitte.fms.model.Flight;

public interface FlightDao {
    int save(Flight flight);

    Optional<Flight> findById(long flightId);

    Optional<Flight> findByFlightNumber(String flightNumber);

    List<Flight> findAll();

    List<Flight> findBySourceAndDestination(String source, String destination);

    int update(Flight flight);

    int deleteById(long flightId);
}
