package com.cdac.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.cdac.entities.LoginDetails;
import com.cdac.repository.LoginDetailsRepository;

import lombok.RequiredArgsConstructor;

// Bridges our login_details table with Spring Security authentication
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final LoginDetailsRepository loginDetailsRepository;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		// Load only active users (status = true)
		LoginDetails user = loginDetailsRepository.findByEmailAndStatusTrue(email)
				.orElseThrow(() -> new UsernameNotFoundException("Active user not found with email: " + email));

		// Wrap email, BCrypt password, and role into Spring Security's User object
		return new User(
				user.getEmail(),
				user.getPassword(),
				List.of(new SimpleGrantedAuthority(user.getRole().name())));
	}

}
