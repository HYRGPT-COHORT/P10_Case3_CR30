package com.deloitte.fms.service;

import java.util.List;

import com.deloitte.fms.model.Flight;

public interface FlightService {
    int saveFlight(Flight flight);

    List<Flight> searchFlights(String source, String destination);

    boolean existsByFlightNumber(String flightNumber);
}
