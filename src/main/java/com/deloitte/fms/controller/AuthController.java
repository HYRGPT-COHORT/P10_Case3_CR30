package com.deloitte.fms.controller;

import jakarta.validation.Valid;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

import com.deloitte.fms.constants.AppConstants;
import com.deloitte.fms.controller.form.LoginForm;
import com.deloitte.fms.controller.form.SignupForm;
import com.deloitte.fms.dto.LoginRequestDto;
import com.deloitte.fms.dto.LoginResponseDto;
import com.deloitte.fms.dto.SignupRequestDto;
import com.deloitte.fms.dto.SignupResponseDto;
import com.deloitte.fms.service.AuthService;

@Controller
@RequestMapping("/auth")
public class AuthController {
	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	// Render signup form page.
	@GetMapping("/signup")
	public String signupPage(Model model) {
		if (!model.containsAttribute("signupForm")) {
			model.addAttribute("signupForm", new SignupForm());
		}
		return AppConstants.VIEW_SIGNUP;
	}

	// Process signup form request.
	@PostMapping("/signup")
	public String signupSubmit(@Valid @ModelAttribute("signupForm") SignupForm signupForm,
			BindingResult bindingResult,
			Model model) {
		if (bindingResult.hasErrors()) {
			return AppConstants.VIEW_SIGNUP;
		}

		try {
			SignupRequestDto requestDto = new SignupRequestDto(
					signupForm.getEmail(),
					signupForm.getPassword(),
					signupForm.getRole());
			SignupResponseDto responseDto = authService.signup(requestDto);

			if (responseDto.isSuccess()) {
				model.addAttribute(AppConstants.ATTR_SUCCESS_MESSAGE, responseDto.getMessage());
			} else {
				model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE, responseDto.getMessage());
			}
		} catch (DataAccessException ex) {
			model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Database query error: " + extractErrorDetail(ex));
		}

		return AppConstants.VIEW_SIGNUP;
	}

	@GetMapping("/login")
	// Render login form page.
	public String loginPage(Model model) {
		if (!model.containsAttribute("loginForm")) {
			model.addAttribute("loginForm", new LoginForm());
		}
		return AppConstants.VIEW_LOGIN;
	}

	// Process login form request.
	@PostMapping("/login")
	public String loginSubmit(@Valid @ModelAttribute("loginForm") LoginForm loginForm,
			BindingResult bindingResult,
			Model model,
			HttpSession session) {
		if (bindingResult.hasErrors()) {
			return AppConstants.VIEW_LOGIN;
		}

		try {
			LoginRequestDto requestDto = new LoginRequestDto(loginForm.getEmail(), loginForm.getPassword());
			LoginResponseDto responseDto = authService.login(requestDto);

			if (!responseDto.isAuthenticated()) {
				model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Invalid email or password.");
				return AppConstants.VIEW_LOGIN;
			}

			session.setAttribute(AppConstants.SESSION_LOGGED_IN_USER_ID, responseDto.getUserId());
			session.setAttribute(AppConstants.SESSION_LOGGED_IN_USER_EMAIL, responseDto.getEmail());
			session.setAttribute(AppConstants.SESSION_LOGGED_IN_USER_ROLE, responseDto.getRole());

			Object pendingRedirect = session.getAttribute(AppConstants.SESSION_POST_LOGIN_REDIRECT);
			if (pendingRedirect instanceof String) {
				String redirectPath = (String) pendingRedirect;
				if (!redirectPath.trim().isEmpty()) {
				session.removeAttribute(AppConstants.SESSION_POST_LOGIN_REDIRECT);
				return "redirect:" + redirectPath;
				}
			}

			if ("ADMIN".equalsIgnoreCase(responseDto.getRole())) {
				return AppConstants.REDIRECT_ADMIN_DASHBOARD;
			}

			model.addAttribute(AppConstants.ATTR_SUCCESS_MESSAGE, "Login successful.");
			return AppConstants.REDIRECT_USER_DASHBOARD;
		} catch (DataAccessException ex) {
			model.addAttribute(AppConstants.ATTR_ERROR_MESSAGE, "Database query error: " + extractErrorDetail(ex));
			return AppConstants.VIEW_LOGIN;
		}
	}

	// Extract detailed database error.
	private String extractErrorDetail(DataAccessException ex) {
		Throwable mostSpecific = ex.getMostSpecificCause();
		if (mostSpecific != null && mostSpecific.getMessage() != null && !mostSpecific.getMessage().isEmpty()) {
			return mostSpecific.getMessage();
		}
		return ex.getMessage();
	}
}

