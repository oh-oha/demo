package com.example.demo.controller;

import com.example.demo.form.RegistrationForm;
import com.example.demo.service.DuplicateUsernameException;
import com.example.demo.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Locale;

@Controller
public class RegisterController {

	private final UserAccountService userAccountService;
	private final MessageSource messageSource;

	public RegisterController(UserAccountService userAccountService, MessageSource messageSource) {
		this.userAccountService = userAccountService;
		this.messageSource = messageSource;
	}

	@GetMapping("/register")
	public String form(Authentication authentication, Model model) {
		if (isLoggedIn(authentication)) {
			return "redirect:/events";
		}
		model.addAttribute("registrationForm", new RegistrationForm());
		return "register";
	}

	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm registrationForm,
			BindingResult bindingResult) {
		if (StringUtils.hasText(registrationForm.getPassword())
				&& StringUtils.hasText(registrationForm.getConfirmPassword())
				&& !registrationForm.getPassword().equals(registrationForm.getConfirmPassword())) {
			bindingResult.rejectValue("confirmPassword", "mismatch", message("validation.user.password.mismatch"));
		}
		if (!bindingResult.hasFieldErrors("username")
				&& userAccountService.usernameExists(registrationForm.getUsername())) {
			bindingResult.rejectValue("username", "duplicate", message("validation.user.username.duplicate"));
		}
		if (bindingResult.hasErrors()) {
			clearPasswords(registrationForm);
			return "register";
		}
		try {
			userAccountService.register(registrationForm.getUsername(), registrationForm.getPassword());
		}
		catch (DuplicateUsernameException ex) {
			bindingResult.rejectValue("username", "duplicate", message("validation.user.username.duplicate"));
			clearPasswords(registrationForm);
			return "register";
		}
		return "redirect:/login?registered";
	}

	private void clearPasswords(RegistrationForm registrationForm) {
		registrationForm.setPassword("");
		registrationForm.setConfirmPassword("");
	}

	private String message(String code) {
		return messageSource.getMessage(code, null, Locale.JAPAN);
	}

	private boolean isLoggedIn(Authentication authentication) {
		return authentication != null && authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken);
	}
}
