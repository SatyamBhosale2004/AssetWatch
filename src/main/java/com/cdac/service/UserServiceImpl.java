package com.cdac.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.custom.exceptions.AuthenticationException;
import com.cdac.custom.exceptions.ResourceNotFoundException;
import com.cdac.entities.LoginDetails;
import com.cdac.entities.Role;
import com.cdac.repository.LoginDetailsRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final LoginDetailsRepository loginDetailsRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	@Transactional
	public LoginDetails registerUser(LoginDetails user) {
		String cleanEmail = user.getEmail().trim().toLowerCase();
		if (loginDetailsRepository.existsByEmailIgnoreCase(cleanEmail)) {
			throw new AuthenticationException("Email already exists. Please use a different email.");
		}
		user.setEmail(cleanEmail);
		// Always hash password with BCrypt and assign default ROLE_USER on signup
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		user.setRole(Role.ROLE_USER);
		user.setStatus(true);
		return loginDetailsRepository.save(user);
	}

	@Override
	public LoginDetails findByEmail(String email) {
		return loginDetailsRepository.findByEmailAndStatusTrue(email)
				.orElseThrow(() -> new ResourceNotFoundException("Active user not found: " + email));
	}

	@Override
	public LoginDetails findById(Long userId) {
		return loginDetailsRepository.findById(userId)
				.filter(LoginDetails::isStatus)
				.orElseThrow(() -> new ResourceNotFoundException("Active user not found with id: " + userId));
	}

	@Override
	public List<LoginDetails> getAllActiveUsers() {
		return loginDetailsRepository.findByStatusTrue();
	}

	@Override
	public List<LoginDetails> getAllActiveEmployees() {
		return loginDetailsRepository.findByStatusTrueAndRole(Role.ROLE_USER);
	}

	@Override
	@Transactional
	public String softDeleteUser(Long userId) {
		LoginDetails user = findById(userId);
		user.setStatus(false); // Hibernate dirty checking saves update on commit
		return "User soft-deleted successfully.";
	}

}
