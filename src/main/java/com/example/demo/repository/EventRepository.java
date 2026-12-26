package com.example.demo.repository;

import com.example.demo.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

	List<Event> findByOwnerUsernameOrderByEventDateAscIdAsc(String username);

	Optional<Event> findByIdAndOwnerUsername(Long id, String username);
}
