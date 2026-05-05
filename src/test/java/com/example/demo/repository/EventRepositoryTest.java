package com.example.demo.repository;

import com.example.demo.entity.Event;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EventRepositoryTest {

	@Autowired
	private EventRepository eventRepository;

	@Test
	void saveAndFindById() {
		Event event = new Event();
		event.setTitle("単体テスト");
		event.setEventDate(LocalDate.of(2026, 6, 1));
		event.setLocation("東京");

		Event saved = eventRepository.save(event);
		assertThat(saved.getId()).isNotNull();

		assertThat(eventRepository.findById(saved.getId())).hasValueSatisfying(e -> {
			assertThat(e.getTitle()).isEqualTo("単体テスト");
			assertThat(e.getEventDate()).isEqualTo(LocalDate.of(2026, 6, 1));
			assertThat(e.getLocation()).isEqualTo("東京");
		});
	}

	@Test
	void findAllOrdersByDefault() {
		eventRepository.save(sample("A", LocalDate.of(2026, 1, 1)));
		eventRepository.save(sample("B", LocalDate.of(2026, 2, 1)));

		List<Event> all = eventRepository.findAll();
		assertThat(all).hasSize(2);
	}

	@Test
	void deleteById() {
		Event saved = eventRepository.save(sample("削除対象", LocalDate.of(2026, 3, 1)));
		Long id = saved.getId();

		eventRepository.deleteById(id);

		assertThat(eventRepository.findById(id)).isEmpty();
	}

	private static Event sample(String title, LocalDate date) {
		Event e = new Event();
		e.setTitle(title);
		e.setEventDate(date);
		return e;
	}
}
