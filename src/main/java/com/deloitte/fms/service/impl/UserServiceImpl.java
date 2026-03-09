package com.deloitte.fms.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.deloitte.fms.model.Flight;
import com.deloitte.fms.service.FlightService;
import com.deloitte.fms.service.UserService;

@Service
public class UserServiceImpl implements UserService {
    private final FlightService flightService;

    public UserServiceImpl(FlightService flightService) {
        this.flightService = flightService;
    }

    // Delegate user flight search.
    @Override
    public List<Flight> searchFlights(String source, String destination) {
        return flightService.searchFlights(source, destination);
    }
}
