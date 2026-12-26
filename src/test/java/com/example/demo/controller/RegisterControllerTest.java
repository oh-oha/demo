package com.example.demo.controller;

import com.example.demo.service.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Locale;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(RegisterController.class)
@AutoConfigureMockMvc(addFilters = false)
class RegisterControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UserAccountService userAccountService;

	@MockBean
	private MessageSource messageSource;

	@BeforeEach
	void stubMessages() {
		when(messageSource.getMessage(eq("validation.user.password.mismatch"), isNull(), any(Locale.class)))
				.thenReturn("パスワードが一致しません。");
		when(messageSource.getMessage(eq("validation.user.username.duplicate"), isNull(), any(Locale.class)))
				.thenReturn("このユーザー名はすでに使われています。");
	}

	@Test
	void formReturnsRegistrationView() throws Exception {
		mockMvc.perform(get("/register"))
				.andExpect(status().isOk())
				.andExpect(view().name("register"))
				.andExpect(model().attributeExists("registrationForm"));
	}

	@Test
	void registerValidRedirectsToLogin() throws Exception {
		mockMvc.perform(post("/register")
						.param("username", "alice")
						.param("password", "password1")
						.param("confirmPassword", "password1"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?registered"));

		verify(userAccountService).register("alice", "password1");
	}

	@Test
	void registerRejectsMismatchedPassword() throws Exception {
		mockMvc.perform(post("/register")
						.param("username", "alice")
						.param("password", "password1")
						.param("confirmPassword", "password2"))
				.andExpect(status().isOk())
				.andExpect(view().name("register"));

		verify(userAccountService, never()).register(any(), any());
	}

	@Test
	void registerRejectsDuplicateUsername() throws Exception {
		when(userAccountService.usernameExists("alice")).thenReturn(true);

		mockMvc.perform(post("/register")
						.param("username", "alice")
						.param("password", "password1")
						.param("confirmPassword", "password1"))
				.andExpect(status().isOk())
				.andExpect(view().name("register"));

		verify(userAccountService, never()).register(any(), any());
	}
}
