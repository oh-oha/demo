package com.example.demo.controller;

import com.example.demo.entity.Event;
import com.example.demo.service.EventService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.context.MessageSource;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;
import java.util.Optional;

@Controller
@RequestMapping("/events")
public class EventController {

	private final EventService eventService;
	private final MessageSource messageSource;

	public EventController(EventService eventService, MessageSource messageSource) {
		this.eventService = eventService;
		this.messageSource = messageSource;
	}

	@InitBinder
	void initBinder(WebDataBinder binder) {
		binder.setDisallowedFields("owner", "owner.id", "owner.username", "owner.password");
	}

	private String message(String code) {
		return messageSource.getMessage(code, null, Locale.JAPAN);
	}

	@GetMapping
	public String list(Model model, Authentication authentication) {
		model.addAttribute("events", eventService.findAllFor(authentication.getName()));
		return "events/list";
	}

	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("event", new Event());
		model.addAttribute("formTitle", "イベント登録");
		return "events/form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("event") Event event, BindingResult bindingResult, Model model,
			Authentication authentication) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("formTitle", "イベント登録");
			return "events/form";
		}
		eventService.create(event, authentication.getName());
		return "redirect:/events";
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes,
			Authentication authentication) {
		Optional<Event> optional = eventService.findByIdFor(id, authentication.getName());
		if (optional.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", message("error.event.notFound"));
			return "redirect:/events";
		}
		model.addAttribute("event", optional.get());
		model.addAttribute("formTitle", "イベント編集");
		return "events/form";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id,
			@Valid @ModelAttribute("event") Event event,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes,
			Authentication authentication) {
		if (bindingResult.hasErrors()) {
			event.setId(id);
			model.addAttribute("formTitle", "イベント編集");
			return "events/form";
		}
		if (!eventService.update(id, event, authentication.getName())) {
			redirectAttributes.addFlashAttribute("errorMessage", message("error.event.notFound"));
			return "redirect:/events";
		}
		return "redirect:/events";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes, Authentication authentication) {
		if (!eventService.delete(id, authentication.getName())) {
			redirectAttributes.addFlashAttribute("errorMessage", message("error.event.notFound"));
			return "redirect:/events";
		}
		redirectAttributes.addFlashAttribute("successMessage", message("success.event.deleted"));
		return "redirect:/events";
	}
}
