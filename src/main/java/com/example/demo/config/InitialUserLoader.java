package com.example.demo.config;

import com.example.demo.service.UserAccountService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class InitialUserLoader implements ApplicationRunner {

	private final UserAccountService userAccountService;
	private final String username;
	private final String password;

	public InitialUserLoader(UserAccountService userAccountService,
			@Value("${app.security.bootstrap.username:}") String username,
			@Value("${app.security.bootstrap.password:}") String password) {
		this.userAccountService = userAccountService;
		this.username = username;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		userAccountService.ensureBootstrapUser(username, password);
	}
}
