package com.example.demo.service;

public class DuplicateUsernameException extends RuntimeException {

	public DuplicateUsernameException(String username) {
		super(username);
	}
}
