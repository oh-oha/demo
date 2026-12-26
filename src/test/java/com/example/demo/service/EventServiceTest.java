package com.example.demo.service;

import com.example.demo.entity.AppUser;
import com.example.demo.entity.Event;
import com.example.demo.repository.AppUserRepository;
import com.example.demo.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(EventService.class)
class EventServiceTest {

	@Autowired
	private EventService eventService;

	@Autowired
	private EventRepository eventRepository;

	@Autowired
	private AppUserRepository appUserRepository;

	@BeforeEach
	void users() {
		saveUser("user01");
		saveUser("user02");
	}

	@Test
	void findAllForReturnsOnlyThatUsersEvents() {
		eventService.create(sample("ユーザー01の予定", LocalDate.of(2026, 4, 2)), "user01");
		eventService.create(sample("ユーザー01の先の予定", LocalDate.of(2026, 4, 1)), "user01");
		eventService.create(sample("ユーザー02の予定", LocalDate.of(2026, 4, 3)), "user02");

		assertThat(eventService.findAllFor("user01"))
				.extracting(Event::getTitle)
				.containsExactly("ユーザー01の先の予定", "ユーザー01の予定");
		assertThat(eventService.findAllFor("user02"))
				.extracting(Event::getTitle)
				.containsExactly("ユーザー02の予定");
	}

	@Test
	void findByIdForHidesAnotherUsersEvent() {
		Event own = eventService.create(sample("自分の予定", LocalDate.of(2026, 5, 1)), "user01");

		assertThat(eventService.findByIdFor(own.getId(), "user01")).isPresent();
		assertThat(eventService.findByIdFor(own.getId(), "user02")).isEmpty();
		assertThat(eventService.findByIdFor(9_999L, "user01")).isEmpty();
	}

	@Test
	void updateKeepsOwnerAndRejectsAnotherUser() {
		Event own = eventService.create(sample("旧", LocalDate.of(2026, 7, 1)), "user01");
		Event changes = sample("更新後", LocalDate.of(2026, 7, 2));
		changes.setLocation("会議室");

		assertThat(eventService.update(own.getId(), changes, "user02")).isFalse();
		assertThat(eventRepository.findById(own.getId())).hasValueSatisfying(e -> {
			assertThat(e.getTitle()).isEqualTo("旧");
			assertThat(e.getOwner().getUsername()).isEqualTo("user01");
		});

		assertThat(eventService.update(own.getId(), changes, "user01")).isTrue();
		assertThat(eventRepository.findById(own.getId())).hasValueSatisfying(e -> {
			assertThat(e.getTitle()).isEqualTo("更新後");
			assertThat(e.getLocation()).isEqualTo("会議室");
			assertThat(e.getOwner().getUsername()).isEqualTo("user01");
		});
	}

	@Test
	void deleteRemovesOnlyTheOwnersEvent() {
		Event own = eventService.create(sample("削除", LocalDate.of(2026, 8, 1)), "user01");

		assertThat(eventService.delete(own.getId(), "user02")).isFalse();
		assertThat(eventRepository.findById(own.getId())).isPresent();

		assertThat(eventService.delete(own.getId(), "user01")).isTrue();
		assertThat(eventRepository.findById(own.getId())).isEmpty();
	}

	private void saveUser(String username) {
		AppUser user = new AppUser();
		user.setUsername(username);
		user.setPassword("password");
		appUserRepository.save(user);
	}

	private static Event sample(String title, LocalDate date) {
		Event event = new Event();
		event.setTitle(title);
		event.setEventDate(date);
		return event;
	}
}
