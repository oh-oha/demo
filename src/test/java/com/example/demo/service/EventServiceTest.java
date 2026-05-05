package com.example.demo.service;

import com.example.demo.entity.Event;
import com.example.demo.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(EventService.class)
class EventServiceTest {

	@Autowired
	private EventService eventService;

	@Autowired
	private EventRepository eventRepository;

	@Test
	void findAllDelegatesToRepository() {
		persist("イベント1", LocalDate.of(2026, 4, 1));
		persist("イベント2", LocalDate.of(2026, 4, 2));

		assertThat(eventService.findAll()).hasSize(2);
	}

	@Test
	void findByIdWhenPresent() {
		Event saved = persist("検索", LocalDate.of(2026, 5, 1));

		Optional<Event> found = eventService.findById(saved.getId());

		assertThat(found).hasValueSatisfying(e -> assertThat(e.getTitle()).isEqualTo("検索"));
	}

	@Test
	void findByIdWhenMissing() {
		assertThat(eventService.findById(9_999L)).isEmpty();
	}

	@Test
	void savePersistsAndReturnsManaged() {
		Event e = new Event();
		e.setTitle("新規");
		e.setEventDate(LocalDate.of(2026, 7, 1));

		Event saved = eventService.save(e);

		assertThat(saved.getId()).isNotNull();
		assertThat(eventRepository.findById(saved.getId())).isPresent();
	}

	@Test
	void deleteByIdRemovesRow() {
		Event saved = persist("削除", LocalDate.of(2026, 8, 1));
		Long id = saved.getId();

		eventService.deleteById(id);

		assertThat(eventRepository.findById(id)).isEmpty();
	}

	private Event persist(String title, LocalDate date) {
		Event e = new Event();
		e.setTitle(title);
		e.setEventDate(date);
		return eventRepository.save(e);
	}
}
