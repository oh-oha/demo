package com.example.demo.controller;

import com.example.demo.entity.Event;
import com.example.demo.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(EventController.class)
@AutoConfigureMockMvc(addFilters = false)
class EventControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private EventService eventService;

	@MockBean
	private MessageSource messageSource;

	@BeforeEach
	void stubMessages() {
		when(messageSource.getMessage(eq("error.event.notFound"), isNull(), any(Locale.class)))
				.thenReturn("指定したイベントは存在しません。");
		when(messageSource.getMessage(eq("success.event.deleted"), isNull(), any(Locale.class)))
				.thenReturn("イベントを削除しました。");
	}

	@Test
	void listReturnsView() throws Exception {
		when(eventService.findAllFor("user01")).thenReturn(List.of());

		mockMvc.perform(get("/events").with(asUser("user01")))
				.andExpect(status().isOk())
				.andExpect(view().name("events/list"))
				.andExpect(model().attributeExists("events"));
	}

	@Test
	void newFormReturnsEmptyEvent() throws Exception {
		mockMvc.perform(get("/events/new"))
				.andExpect(status().isOk())
				.andExpect(view().name("events/form"))
				.andExpect(model().attributeExists("event"));
	}

	@Test
	void createValidRedirects() throws Exception {
		mockMvc.perform(post("/events")
						.with(asUser("user01"))
						.param("title", "勉強会")
						.param("eventDate", "2026-09-01")
						.param("location", "オンライン"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"));

		verify(eventService).create(any(Event.class), eq("user01"));
	}

	@Test
	void createInvalidReturnsForm() throws Exception {
		mockMvc.perform(post("/events")
						.with(asUser("user01"))
						.param("title", "")
						.param("eventDate", ""))
				.andExpect(status().isOk())
				.andExpect(view().name("events/form"));

		verify(eventService, never()).create(any(Event.class), any());
	}

	@Test
	void editFormWhenFound() throws Exception {
		Event e = new Event();
		e.setId(1L);
		e.setTitle("既存");
		e.setEventDate(LocalDate.of(2026, 10, 1));
		when(eventService.findByIdFor(1L, "user01")).thenReturn(Optional.of(e));

		mockMvc.perform(get("/events/1/edit").with(asUser("user01")))
				.andExpect(status().isOk())
				.andExpect(view().name("events/form"))
				.andExpect(model().attribute("event", e));
	}

	@Test
	void editFormWhenMissingRedirectsWithFlash() throws Exception {
		when(eventService.findByIdFor(99L, "user01")).thenReturn(Optional.empty());

		mockMvc.perform(get("/events/99/edit").with(asUser("user01")))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"))
				.andExpect(flash().attribute("errorMessage", "指定したイベントは存在しません。"));
	}

	@Test
	void updateValidRedirects() throws Exception {
		when(eventService.update(eq(2L), any(Event.class), eq("user01"))).thenReturn(true);

		mockMvc.perform(post("/events/2")
						.with(asUser("user01"))
						.param("id", "2")
						.param("title", "更新後")
						.param("eventDate", "2026-11-15"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"));

		verify(eventService).update(eq(2L), any(Event.class), eq("user01"));
	}

	@Test
	void updateWhenMissingRedirects() throws Exception {
		when(eventService.update(eq(3L), any(Event.class), eq("user01"))).thenReturn(false);

		mockMvc.perform(post("/events/3")
						.with(asUser("user01"))
						.param("id", "3")
						.param("title", "のみ")
						.param("eventDate", "2026-12-01"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"))
				.andExpect(flash().attribute("errorMessage", "指定したイベントは存在しません。"));
	}

	@Test
	void deleteWhenFoundRedirectsWithSuccessFlash() throws Exception {
		when(eventService.delete(4L, "user01")).thenReturn(true);

		mockMvc.perform(post("/events/4/delete").with(asUser("user01")))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"))
				.andExpect(flash().attribute("successMessage", "イベントを削除しました。"));

		verify(eventService).delete(4L, "user01");
	}

	@Test
	void deleteWhenMissingRedirectsWithErrorFlash() throws Exception {
		when(eventService.delete(5L, "user01")).thenReturn(false);

		mockMvc.perform(post("/events/5/delete").with(asUser("user01")))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"))
				.andExpect(flash().attribute("errorMessage", "指定したイベントは存在しません。"));
	}

	private static RequestPostProcessor asUser(String username) {
		return request -> {
			request.setUserPrincipal(new UsernamePasswordAuthenticationToken(username, "password",
					AuthorityUtils.createAuthorityList("ROLE_USER")));
			return request;
		};
	}
}
