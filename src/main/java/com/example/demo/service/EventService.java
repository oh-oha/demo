package com.example.demo.service;

import com.example.demo.entity.Event;
import com.example.demo.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EventService {

	private final EventRepository eventRepository;

	public EventService(EventRepository eventRepository) {
		this.eventRepository = eventRepository;
	}

	@Transactional(readOnly = true)
	public List<Event> findAll() {
		return eventRepository.findAll();
	}

	@Transactional(readOnly = true)
	public Optional<Event> findById(Long id) {
		return eventRepository.findById(id);
	}

	public Event save(Event event) {
		return eventRepository.save(event);
	}

	public void deleteById(Long id) {
		eventRepository.deleteById(id);
	}
}
