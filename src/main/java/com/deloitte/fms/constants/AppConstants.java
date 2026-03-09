package com.deloitte.fms.constants;

public final class AppConstants {
    private AppConstants() {
    }

    public static final String ATTR_ERROR_MESSAGE = "errorMessage";
    public static final String ATTR_SUCCESS_MESSAGE = "successMessage";
    public static final String ATTR_FLIGHT = "flight";
    public static final String ATTR_BOOKING_FORM = "bookingForm";
    public static final String ATTR_BOOKING_DRAFT = "bookingDraft";
    public static final String ATTR_PASSENGER_FORM = "passengerForm";
    public static final String ATTR_PASSENGER_INDEX = "passengerIndex";
    public static final String ATTR_PASSENGER_COUNT = "passengerCount";
    public static final String ATTR_TICKET = "ticket";
    public static final String ATTR_BOOKINGS = "bookings";
    public static final String ATTR_PASSENGER_TICKETS = "passengerTickets";
    public static final String ATTR_UPCOMING_JOURNEYS = "upcomingJourneys";
    public static final String ATTR_COMPLETED_JOURNEYS = "completedJourneys";
    public static final String ATTR_CURRENT_DATE = "currentDate";

    public static final String SESSION_LOGGED_IN_USER_ID = "loggedInUserId";
    public static final String SESSION_LOGGED_IN_USER_EMAIL = "loggedInUserEmail";
    public static final String SESSION_LOGGED_IN_USER_ROLE = "loggedInUserRole";
    public static final String SESSION_POST_LOGIN_REDIRECT = "postLoginRedirect";

    public static final String VIEW_LOGIN = "login";
    public static final String VIEW_SIGNUP = "signup";
    public static final String VIEW_BOOKING_FORM = "booking-form";
    public static final String VIEW_ADD_PASSENGER = "add-passenger";
    public static final String VIEW_BOOKING_CONFIRMATION = "booking-confirmation";
    public static final String VIEW_USER_DASHBOARD = "user-dashboard";
    public static final String VIEW_USER_BOOKINGS = "my-bookings";
    public static final String VIEW_USER_SEARCH_FLIGHTS = "user-search-flights";
    public static final String VIEW_TICKET = "ticket-view";
    public static final String VIEW_ADMIN_DASHBOARD = "admin-dashboard";
    public static final String VIEW_ADD_FLIGHT = "add-flight";
    public static final String VIEW_FLIGHTS = "view-flights";

    public static final String REDIRECT_AUTH_LOGIN = "redirect:/auth/login";
    public static final String REDIRECT_USER_DASHBOARD = "redirect:/user/dashboard";
    public static final String REDIRECT_ADMIN_DASHBOARD = "redirect:/admin/dashboard";
    public static final String REDIRECT_USER_BOOKINGS = "redirect:/user/bookings";
    public static final String REDIRECT_USER_SEARCH_FLIGHTS = "redirect:/user/search-flights";
    public static final String REDIRECT_BOOKING_PASSENGER_BASE = "redirect:/booking/passenger/";
    public static final String REDIRECT_BOOKING_PASSENGER_FIRST = "redirect:/booking/passenger/1";
    public static final String REDIRECT_ADMIN_FLIGHTS_VIEW = "redirect:/admin/flights/view";
}
