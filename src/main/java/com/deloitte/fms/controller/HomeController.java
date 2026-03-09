package com.deloitte.fms.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.deloitte.fms.controller.form.SearchFlightForm;
import com.deloitte.fms.model.Flight;
import com.deloitte.fms.service.UserService;

@Controller
public class HomeController {

	private final UserService userService;

	public HomeController(UserService userService) {
		this.userService = userService;
	}

	// Render public home page.
	@GetMapping({"/", "/home"})
	public String home(Model model) {
		if (!model.containsAttribute("searchFlightForm")) {
			model.addAttribute("searchFlightForm", new SearchFlightForm());
		}
		return "home";
	}

	// Handle home search submit.
	@PostMapping("/search-flights")
	public String searchFlightsFromHome(@Valid @ModelAttribute("searchFlightForm") SearchFlightForm searchFlightForm,
			BindingResult bindingResult,
			Model model) {
		if (bindingResult.hasErrors()) {
			return "home";
		}

		String source = searchFlightForm.getSource().trim();
		String destination = searchFlightForm.getDestination().trim();
		List<Flight> flights = userService.searchFlights(source, destination);
		model.addAttribute("flights", flights);
		model.addAttribute("source", source);
		model.addAttribute("destination", destination);
		model.addAttribute("date", searchFlightForm.getDate());
		return "public-flight-results";
	}

	// Handle query-string flight search.
	@GetMapping("/search-flights")
	public String searchFlights(@RequestParam(value = "source", required = false) String source,
			@RequestParam(value = "destination", required = false) String destination,
			@RequestParam(value = "date", required = false) String date,
			Model model) {

		if (source != null && destination != null && !source.trim().isEmpty() && !destination.trim().isEmpty()) {
			List<Flight> flights = userService.searchFlights(source, destination);
			model.addAttribute("flights", flights);
			model.addAttribute("source", source);
			model.addAttribute("destination", destination);
			model.addAttribute("date", date);
		}

		return "public-flight-results";
	}
}


