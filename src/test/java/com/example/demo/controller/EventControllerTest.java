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
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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
		when(eventService.findAll()).thenReturn(List.of());

		mockMvc.perform(get("/events"))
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
						.param("title", "勉強会")
						.param("eventDate", "2026-09-01")
						.param("location", "オンライン"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"));

		verify(eventService).save(any(Event.class));
	}

	@Test
	void createInvalidReturnsForm() throws Exception {
		mockMvc.perform(post("/events")
						.param("title", "")
						.param("eventDate", ""))
				.andExpect(status().isOk())
				.andExpect(view().name("events/form"));

		verify(eventService, never()).save(any(Event.class));
	}

	@Test
	void editFormWhenFound() throws Exception {
		Event e = new Event();
		e.setId(1L);
		e.setTitle("既存");
		e.setEventDate(LocalDate.of(2026, 10, 1));
		when(eventService.findById(1L)).thenReturn(Optional.of(e));

		mockMvc.perform(get("/events/1/edit"))
				.andExpect(status().isOk())
				.andExpect(view().name("events/form"))
				.andExpect(model().attribute("event", e));
	}

	@Test
	void editFormWhenMissingRedirectsWithFlash() throws Exception {
		when(eventService.findById(99L)).thenReturn(Optional.empty());

		mockMvc.perform(get("/events/99/edit"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"))
				.andExpect(flash().attribute("errorMessage", "指定したイベントは存在しません。"));
	}

	@Test
	void updateValidRedirects() throws Exception {
		Event existing = new Event();
		existing.setId(2L);
		existing.setTitle("旧");
		existing.setEventDate(LocalDate.of(2026, 1, 1));
		when(eventService.findById(2L)).thenReturn(Optional.of(existing));

		mockMvc.perform(post("/events/2")
						.param("id", "2")
						.param("title", "更新後")
						.param("eventDate", "2026-11-15"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"));

		verify(eventService).save(any(Event.class));
	}

	@Test
	void updateWhenMissingRedirects() throws Exception {
		when(eventService.findById(3L)).thenReturn(Optional.empty());

		mockMvc.perform(post("/events/3")
						.param("id", "3")
						.param("title", "のみ")
						.param("eventDate", "2026-12-01"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"))
				.andExpect(flash().attribute("errorMessage", "指定したイベントは存在しません。"));

		verify(eventService, never()).save(any(Event.class));
	}

	@Test
	void deleteWhenFoundRedirectsWithSuccessFlash() throws Exception {
		Event e = new Event();
		e.setId(4L);
		when(eventService.findById(4L)).thenReturn(Optional.of(e));

		mockMvc.perform(post("/events/4/delete"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"))
				.andExpect(flash().attribute("successMessage", "イベントを削除しました。"));

		verify(eventService).deleteById(4L);
	}

	@Test
	void deleteWhenMissingRedirectsWithErrorFlash() throws Exception {
		when(eventService.findById(5L)).thenReturn(Optional.empty());

		mockMvc.perform(post("/events/5/delete"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/events"))
				.andExpect(flash().attribute("errorMessage", "指定したイベントは存在しません。"));

		verify(eventService, never()).deleteById(anyLong());
	}
}
