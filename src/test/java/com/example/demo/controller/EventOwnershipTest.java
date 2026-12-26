package com.example.demo.controller;

import com.example.demo.repository.EventRepository;
import com.example.demo.service.UserAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EventOwnershipTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserAccountService userAccountService;

	@Autowired
	private EventRepository eventRepository;

	@Test
	void eachUserSeesOnlyEventsTheyCreated() throws Exception {
		userAccountService.register("user01", "password1");
		userAccountService.register("user02", "password2");

		MockHttpSession user01 = login("user01", "password1");
		MockHttpSession user02 = login("user02", "password2");

		createEvent(user01, "ユーザー01の予定", "2026-12-20");
		createEvent(user02, "ユーザー02の予定", "2026-12-21");

		mockMvc.perform(get("/events").session(user01))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("ユーザー01の予定")))
				.andExpect(content().string(not(containsString("ユーザー02の予定"))));

		mockMvc.perform(get("/events").session(user02))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("ユーザー02の予定")))
				.andExpect(content().string(not(containsString("ユーザー01の予定"))));
	}

	@Test
	void anotherUserCannotOpenAnEventById() throws Exception {
		userAccountService.register("user01", "password1");
		userAccountService.register("user02", "password2");

		MockHttpSession user01 = login("user01", "password1");
		MockHttpSession user02 = login("user02", "password2");
		createEvent(user01, "ユーザー01の予定", "2026-12-20");

		Long id = eventRepository.findByOwnerUsernameOrderByEventDateAscIdAsc("user01").get(0).getId();

		mockMvc.perform(get("/events/" + id + "/edit").session(user02))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"))
				.andExpect(flash().attribute("errorMessage", "指定したイベントは存在しません。"));
	}

	private MockHttpSession login(String username, String password) throws Exception {
		MockHttpSession session = new MockHttpSession();
		mockMvc.perform(post("/login")
						.session(session)
						.param("username", username)
						.param("password", password)
						.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"));
		return session;
	}

	private void createEvent(MockHttpSession session, String title, String eventDate) throws Exception {
		mockMvc.perform(post("/events")
						.session(session)
						.with(csrf())
						.param("title", title)
						.param("eventDate", eventDate))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"));
	}
}
