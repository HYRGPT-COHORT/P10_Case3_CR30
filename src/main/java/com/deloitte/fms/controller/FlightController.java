package com.deloitte.fms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/flights")
public class FlightController {

	// Show flight search page.
	@GetMapping("/search")
	public String searchFlights() {
		return "flights/search";
	}

	// Show flight list page.
	@GetMapping("/list")
	public String listFlights() {
		return "flights/list";
	}
}
