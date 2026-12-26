package com.example.demo.service;

import com.example.demo.config.PasswordConfig;
import com.example.demo.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({UserAccountService.class, DatabaseUserDetailsService.class, PasswordConfig.class})
class UserAccountServiceTest {

	@Autowired
	private UserAccountService userAccountService;

	@Autowired
	private DatabaseUserDetailsService userDetailsService;

	@Autowired
	private AppUserRepository appUserRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void registerStoresMultipleUsersWithEncodedPasswords() {
		userAccountService.register("alice", "password1");
		userAccountService.register("bob", "password2");

		assertThat(appUserRepository.findAll()).hasSize(2);
		assertThat(userDetailsService.loadUserByUsername("alice").getUsername()).isEqualTo("alice");
		assertThat(passwordEncoder.matches("password1",
				userDetailsService.loadUserByUsername("alice").getPassword())).isTrue();
		assertThat(passwordEncoder.matches("password2",
				userDetailsService.loadUserByUsername("bob").getPassword())).isTrue();
		assertThat(passwordEncoder.matches("password1",
				userDetailsService.loadUserByUsername("bob").getPassword())).isFalse();
	}

	@Test
	void registerRejectsDuplicateUsername() {
		userAccountService.register("alice", "password1");

		assertThatThrownBy(() -> userAccountService.register("alice", "password2"))
				.isInstanceOf(DuplicateUsernameException.class);
		assertThat(appUserRepository.findAll()).hasSize(1);
	}

	@Test
	void ensureBootstrapUserCreatesOnceAndKeepsPrefixedPassword() {
		userAccountService.ensureBootstrapUser("admin", "{noop}secret");
		userAccountService.ensureBootstrapUser("admin", "{noop}other");

		assertThat(appUserRepository.findAll()).hasSize(1);
		assertThat(userDetailsService.loadUserByUsername("admin").getPassword()).isEqualTo("{noop}secret");
		assertThat(passwordEncoder.matches("secret",
				userDetailsService.loadUserByUsername("admin").getPassword())).isTrue();
	}

	@Test
	void ensureBootstrapUserSkipsBlankCredentials() {
		userAccountService.ensureBootstrapUser("", "password1");
		userAccountService.ensureBootstrapUser("alice", "  ");

		assertThat(appUserRepository.findAll()).isEmpty();
	}
}
