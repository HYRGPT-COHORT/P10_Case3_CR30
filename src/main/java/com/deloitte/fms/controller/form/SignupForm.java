package com.deloitte.fms.controller.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class SignupForm {

	@NotBlank(message = "Email is required")
	@Email(message = "Enter a valid email format")
	private String email;

	@NotBlank(message = "Password is required")
	@Pattern(
			regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^()_+\\-=])[A-Za-z\\d@$!%*?&#^()_+\\-=]{8,20}$",
			message = "Password must be 8-20 chars with upper, lower, number and special character")
	private String password;

	@NotBlank(message = "Role is required")
	@Pattern(regexp = "^(Admin|User)$", message = "Role must be Admin or User")
	private String role;

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}
}


