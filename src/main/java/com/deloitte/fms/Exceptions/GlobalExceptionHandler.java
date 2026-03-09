package com.deloitte.fms.Exceptions;
 
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.ModelAndView;
 
@ControllerAdvice
public class GlobalExceptionHandler {

	// Handle missing route errors.
	@ExceptionHandler(NoHandlerFoundException.class)
	public ModelAndView handleNotFound(NoHandlerFoundException ex) {
		return buildErrorModel(
				HttpStatus.NOT_FOUND,
				"Page not found",
				"The page you requested does not exist or may have been moved.",
				ex.getMessage()
		);
	}

	// Handle duplicate signup errors.
	@ExceptionHandler(UserAlreadyExistsException.class)
	public ModelAndView handleUserAlreadyExists(UserAlreadyExistsException ex) {
		return buildErrorModel(
				HttpStatus.CONFLICT,
				"Account already exists",
				"Try logging in with your email, or use a different email address.",
				ex.getMessage()
		);
	}

	// Handle unexpected system errors.
	@ExceptionHandler(Exception.class)
	public ModelAndView handleGenericException(Exception ex) {
		return buildErrorModel(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"Something went wrong",
				"Please try again after some time. If the issue persists, contact support.",
				ex.getMessage()
		);
	}

	// Build common error model.
	private ModelAndView buildErrorModel(HttpStatus status, String title, String hint, String message) {
		ModelAndView modelAndView = new ModelAndView("error");
		String safeMessage = (message == null || message.trim().isEmpty())
				? "An unexpected error occurred. Please try again."
				: message;

		modelAndView.addObject("errorCode", status.value());
		modelAndView.addObject("errorTitle", title);
		modelAndView.addObject("errorHint", hint);
		modelAndView.addObject("errorMessage", safeMessage);
		return modelAndView;
	}

}