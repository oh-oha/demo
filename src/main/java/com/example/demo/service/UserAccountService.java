package com.example.demo.service;

import com.example.demo.entity.AppUser;
import com.example.demo.repository.AppUserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserAccountService {

	private final AppUserRepository appUserRepository;
	private final PasswordEncoder passwordEncoder;

	public UserAccountService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
		this.appUserRepository = appUserRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional(readOnly = true)
	public boolean usernameExists(String username) {
		return appUserRepository.existsByUsername(normalize(username));
	}

	@Transactional
	public AppUser register(String username, String rawPassword) {
		String normalized = normalize(username);
		if (appUserRepository.existsByUsername(normalized)) {
			throw new DuplicateUsernameException(normalized);
		}
		AppUser user = new AppUser();
		user.setUsername(normalized);
		user.setPassword(passwordEncoder.encode(rawPassword));
		try {
			return appUserRepository.saveAndFlush(user);
		}
		catch (DataIntegrityViolationException ex) {
			throw new DuplicateUsernameException(normalized);
		}
	}

	/**
	 * 環境変数で渡された初期ユーザーが未登録なら1件作成する。
	 * パスワードが {@code {id}...} 形式ならそのまま保存し、平文ならハッシュ化する。
	 */
	@Transactional
	public void ensureBootstrapUser(String username, String password) {
		if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
			return;
		}
		String normalized = normalize(username);
		if (appUserRepository.existsByUsername(normalized)) {
			return;
		}
		AppUser user = new AppUser();
		user.setUsername(normalized);
		user.setPassword(isEncoded(password) ? password : passwordEncoder.encode(password));
		appUserRepository.save(user);
	}

	private static String normalize(String username) {
		return username == null ? "" : username.trim();
	}

	private static boolean isEncoded(String password) {
		return password.startsWith("{") && password.contains("}");
	}
}
