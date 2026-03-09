package com.deloitte.fms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.deloitte.fms.controller.form.PassengerForm;
import com.deloitte.fms.model.BookingDraft;

public interface BookingService {
    Map<String, Object> getFlight(long flightId);

    BookingDraft prepareDraft(long userId, long flightId, LocalDate journeyDate, int passengers);

    long completeBooking(BookingDraft draft, List<PassengerForm> passengers);

    Map<String, Object> getBookingTicket(long bookingId, long userId);
}
