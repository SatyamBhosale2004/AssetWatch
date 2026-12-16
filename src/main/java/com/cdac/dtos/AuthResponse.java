package com.cdac.dtos;

import com.cdac.entities.Role;

// Login response DTO returning JWT token + user summary
public record AuthResponse(
		String token,
		Long id,
		String fullName,
		String email,
		Role role,
		String message) {

}
