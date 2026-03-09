package com.deloitte.fms.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.deloitte.fms.controller.form.PassengerForm;

public class BookingDraft implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private long userId;
    private long flightId;
    private long flightInstanceId;
    private LocalDate journeyDate;
    private int passengerCount;
    private double totalPrice;
    private String flightNumber;
    private final List<PassengerForm> passengers = new ArrayList<>();

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getFlightId() {
        return flightId;
    }

    public void setFlightId(long flightId) {
        this.flightId = flightId;
    }

    public long getFlightInstanceId() {
        return flightInstanceId;
    }

    public void setFlightInstanceId(long flightInstanceId) {
        this.flightInstanceId = flightInstanceId;
    }

    public LocalDate getJourneyDate() {
        return journeyDate;
    }

    public void setJourneyDate(LocalDate journeyDate) {
        this.journeyDate = journeyDate;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    public void setPassengerCount(int passengerCount) {
        this.passengerCount = passengerCount;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public List<PassengerForm> getPassengers() {
        return passengers;
    }
}
