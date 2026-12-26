package com.example.demo.controller;

import com.example.demo.service.UserAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MultiUserLoginTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserAccountService userAccountService;

	@Test
	void eachRegisteredUserCanLogIn() throws Exception {
		userAccountService.register("alice", "password1");
		userAccountService.register("bob", "password2");

		mockMvc.perform(post("/login")
						.param("username", "alice")
						.param("password", "password1")
						.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"));

		mockMvc.perform(post("/login")
						.param("username", "bob")
						.param("password", "password2")
						.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"));
	}

	@Test
	void wrongPasswordIsRejected() throws Exception {
		userAccountService.register("alice", "password1");

		mockMvc.perform(post("/login")
						.param("username", "alice")
						.param("password", "password2")
						.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?error"));
	}
}
