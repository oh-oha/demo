package com.example.demo.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

	@NotBlank(message = "{validation.user.username.notBlank}")
	@Size(min = 3, max = 50, message = "{validation.user.username.size}")
	@Pattern(regexp = "^[\\p{L}\\p{N}._-]+$", message = "{validation.user.username.pattern}")
	private String username;

	@NotBlank(message = "{validation.user.password.notBlank}")
	@Size(min = 8, max = 72, message = "{validation.user.password.size}")
	private String password;

	@NotBlank(message = "{validation.user.confirmPassword.notBlank}")
	private String confirmPassword;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getConfirmPassword() {
		return confirmPassword;
	}

	public void setConfirmPassword(String confirmPassword) {
		this.confirmPassword = confirmPassword;
	}
}
