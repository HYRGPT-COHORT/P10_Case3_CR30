package com.deloitte.fms.service.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.deloitte.fms.dao.FlightDao;
import com.deloitte.fms.model.Flight;
import com.deloitte.fms.service.FlightService;

@Service
public class FlightServiceImpl implements FlightService {
    private final FlightDao flightDao;

    public FlightServiceImpl(FlightDao flightDao) {
        this.flightDao = flightDao;
    }

    // Validate and save flight.
    @Override
    public int saveFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight details are required");
        }

        String flightNumber = flight.getFlightNumber() == null ? "" : flight.getFlightNumber().trim();
        if (flightNumber.isEmpty()) {
            throw new IllegalArgumentException("Flight number is required");
        }
        if (existsByFlightNumber(flightNumber)) {
            throw new IllegalArgumentException("Flight number already exists.");
        }

        flight.setFlightNumber(flightNumber.toUpperCase(Locale.ROOT));
        return flightDao.save(flight);
    }

    // Search flights by route.
    @Override
    public List<Flight> searchFlights(String source, String destination) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Source is required");
        }
        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination is required");
        }

        return flightDao.findBySourceAndDestination(source, destination);
    }

    // Check duplicate flight number.
    @Override
    public boolean existsByFlightNumber(String flightNumber) {
        if (flightNumber == null || flightNumber.trim().isEmpty()) {
            return false;
        }
        return flightDao.findByFlightNumber(flightNumber.trim()).isPresent();
    }
}
