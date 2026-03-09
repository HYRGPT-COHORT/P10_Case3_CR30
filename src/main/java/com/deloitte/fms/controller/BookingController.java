package com.deloitte.fms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.deloitte.fms.constants.AppConstants;
import com.deloitte.fms.controller.form.BookingForm;
import com.deloitte.fms.controller.form.PassengerForm;
import com.deloitte.fms.model.BookingDraft;
import com.deloitte.fms.service.BookingService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/booking")
public class BookingController {

	private final BookingService bookingService;

	public BookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	// Render booking form page.
	@GetMapping("/form")
	public String bookingForm(@RequestParam("flightId") long flightId, HttpSession session, Model model) {
		Long userId = getLoggedInUserId(session);
		if (userId == null) {
			// Keep post-login return path.
			session.setAttribute(AppConstants.SESSION_POST_LOGIN_REDIRECT, "/booking/form?flightId=" + flightId);
			return AppConstants.REDIRECT_AUTH_LOGIN;
		}

		model.addAttribute(AppConstants.ATTR_FLIGHT, bookingService.getFlight(flightId));
		if (!model.containsAttribute(AppConstants.ATTR_BOOKING_FORM)) {
			BookingForm bookingForm = new BookingForm();
			bookingForm.setFlightId(flightId);
			model.addAttribute(AppConstants.ATTR_BOOKING_FORM, bookingForm);
		}
		return AppConstants.VIEW_BOOKING_FORM;
	}

	// Validate and save draft.
	@PostMapping("/form")
	public String submitBookingForm(@Valid @ModelAttribute("bookingForm") BookingForm bookingForm,
			BindingResult bindingResult,
			HttpSession session,
			Model model) {
		Long userId = getLoggedInUserId(session);
		if (userId == null) {
			session.setAttribute(AppConstants.SESSION_POST_LOGIN_REDIRECT,
					"/booking/form?flightId=" + bookingForm.getFlightId());
			return AppConstants.REDIRECT_AUTH_LOGIN;
		}

		if (bindingResult.hasErrors()) {
			model.addAttribute(AppConstants.ATTR_FLIGHT, bookingService.getFlight(bookingForm.getFlightId()));
			return AppConstants.VIEW_BOOKING_FORM;
		}

		try {
			// Build booking draft object.
			BookingDraft draft = bookingService.prepareDraft(
					userId,
					bookingForm.getFlightId(),
					bookingForm.getJourneyDate(),
					bookingForm.getPassengers());

			session.setAttribute(AppConstants.ATTR_BOOKING_DRAFT, draft);
			return AppConstants.REDIRECT_BOOKING_PASSENGER_FIRST;
		} catch (Exception ex) {
			model.addAttribute(AppConstants.ATTR_FLIGHT, bookingService.getFlight(bookingForm.getFlightId()));
			model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE, ex.getMessage());
			return AppConstants.VIEW_BOOKING_FORM;
		}
	}

	// Render passenger form page.
	@GetMapping("/passenger/{index}")
	public String passengerForm(@PathVariable("index") int index, HttpSession session, Model model) {
		BookingDraft draft = (BookingDraft) session.getAttribute(AppConstants.ATTR_BOOKING_DRAFT);
		if (draft == null) {
			return AppConstants.REDIRECT_USER_SEARCH_FLIGHTS;
		}

		if (index < 1 || index > draft.getPassengerCount()) {
			return AppConstants.REDIRECT_BOOKING_PASSENGER_FIRST;
		}

		int expectedIndex = draft.getPassengers().size() + 1;
		if (index > expectedIndex) {
			return AppConstants.REDIRECT_BOOKING_PASSENGER_BASE + expectedIndex;
		}

		model.addAttribute(AppConstants.ATTR_PASSENGER_INDEX, index);
		model.addAttribute(AppConstants.ATTR_PASSENGER_COUNT, draft.getPassengerCount());
		if (!model.containsAttribute(AppConstants.ATTR_PASSENGER_FORM)) {
			if (index <= draft.getPassengers().size()) {
				model.addAttribute(AppConstants.ATTR_PASSENGER_FORM, draft.getPassengers().get(index - 1));
			} else {
				model.addAttribute(AppConstants.ATTR_PASSENGER_FORM, new PassengerForm());
			}
		}
		return AppConstants.VIEW_ADD_PASSENGER;
	}

	// Save passenger form data.
	@PostMapping("/passenger/{index}")
	public String submitPassenger(@PathVariable("index") int index,
			@Valid @ModelAttribute("passengerForm") PassengerForm passengerForm,
			BindingResult bindingResult,
			HttpSession session,
			Model model) {
		BookingDraft draft = (BookingDraft) session.getAttribute(AppConstants.ATTR_BOOKING_DRAFT);
		if (draft == null) {
			return AppConstants.REDIRECT_USER_SEARCH_FLIGHTS;
		}

		if (index < 1 || index > draft.getPassengerCount()) {
			return AppConstants.REDIRECT_BOOKING_PASSENGER_FIRST;
		}

		int expectedIndex = draft.getPassengers().size() + 1;
		if (index != expectedIndex) {
			// Enforce passenger entry order.
			return AppConstants.REDIRECT_BOOKING_PASSENGER_BASE + expectedIndex;
		}

		if (bindingResult.hasErrors()) {
			model.addAttribute(AppConstants.ATTR_PASSENGER_INDEX, index);
			model.addAttribute(AppConstants.ATTR_PASSENGER_COUNT, draft.getPassengerCount());
			return AppConstants.VIEW_ADD_PASSENGER;
		}

		draft.getPassengers().add(passengerForm);

		if (index < draft.getPassengerCount()) {
			return AppConstants.REDIRECT_BOOKING_PASSENGER_BASE + (index + 1);
		}

		long bookingId;
		try {
			// Commit booking after final passenger.
			bookingId = bookingService.completeBooking(draft, draft.getPassengers());
		} catch (IllegalStateException ex) {
			model.addAttribute(AppConstants.ATTR_PASSENGER_INDEX, index);
			model.addAttribute(AppConstants.ATTR_PASSENGER_COUNT, draft.getPassengerCount());
			model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE, ex.getMessage());
			return AppConstants.VIEW_ADD_PASSENGER;
		}
		session.removeAttribute(AppConstants.ATTR_BOOKING_DRAFT);

		model.addAttribute("bookingId", bookingId);
		model.addAttribute(AppConstants.ATTR_TICKET, bookingService.getBookingTicket(bookingId, draft.getUserId()));
		return AppConstants.VIEW_BOOKING_CONFIRMATION;
	}

	// Resolve session user id.
	private Long getLoggedInUserId(HttpSession session) {
		Object userIdObj = session.getAttribute(AppConstants.SESSION_LOGGED_IN_USER_ID);
		if (userIdObj instanceof Long) {
			return (Long) userIdObj;
		}
		if (userIdObj instanceof Number) {
			return ((Number) userIdObj).longValue();
		}
		return null;
	}

}


