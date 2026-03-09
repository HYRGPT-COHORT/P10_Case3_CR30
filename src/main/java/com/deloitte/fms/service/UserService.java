package com.deloitte.fms.service;

import java.util.List;

import com.deloitte.fms.model.Flight;

public interface UserService {
    List<Flight> searchFlights(String source, String destination);
}
