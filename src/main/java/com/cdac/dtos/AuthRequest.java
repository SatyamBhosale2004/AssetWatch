package com.cdac.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Login payload DTO used by POST /api/auth/login
public record AuthRequest(
		@NotBlank(message = "Email is required")
		@Email(message = "Invalid email format")
		String email,
		@NotBlank(message = "Password is required")
		String password) {

}
