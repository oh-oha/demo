package com.example.demo.service;

import com.example.demo.entity.AppUser;
import com.example.demo.entity.Event;
import com.example.demo.repository.AppUserRepository;
import com.example.demo.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EventService {

	private final EventRepository eventRepository;
	private final AppUserRepository appUserRepository;

	public EventService(EventRepository eventRepository, AppUserRepository appUserRepository) {
		this.eventRepository = eventRepository;
		this.appUserRepository = appUserRepository;
	}

	@Transactional(readOnly = true)
	public List<Event> findAllFor(String username) {
		return eventRepository.findByOwnerUsernameOrderByEventDateAscIdAsc(username);
	}

	@Transactional(readOnly = true)
	public Optional<Event> findByIdFor(Long id, String username) {
		return eventRepository.findByIdAndOwnerUsername(id, username);
	}

	public Event create(Event event, String username) {
		AppUser owner = appUserRepository.findByUsername(username)
				.orElseThrow(() -> new IllegalStateException("user not found"));
		event.setId(null);
		event.setOwner(owner);
		return eventRepository.save(event);
	}

	public boolean update(Long id, Event changes, String username) {
		Optional<Event> optional = eventRepository.findByIdAndOwnerUsername(id, username);
		if (optional.isEmpty()) {
			return false;
		}
		Event existing = optional.get();
		existing.setTitle(changes.getTitle());
		existing.setEventDate(changes.getEventDate());
		existing.setLocation(changes.getLocation());
		existing.setDescription(changes.getDescription());
		eventRepository.save(existing);
		return true;
	}

	public boolean delete(Long id, String username) {
		Optional<Event> optional = eventRepository.findByIdAndOwnerUsername(id, username);
		if (optional.isEmpty()) {
			return false;
		}
		eventRepository.delete(optional.get());
		return true;
	}
}
