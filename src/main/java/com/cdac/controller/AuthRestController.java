package com.cdac.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.dtos.ApiResponse;
import com.cdac.dtos.AuthRequest;
import com.cdac.dtos.AuthResponse;
import com.cdac.entities.LoginDetails;
import com.cdac.security.JwtUtils;
import com.cdac.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// Minimal REST Auth controller for Postman testing (mirrors instructor's UserAuthController)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

	private final AuthenticationManager authenticationManager;
	private final JwtUtils jwtUtils;
	private final UserService userService;

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
		try {
			String cleanEmail = request.email().trim().toLowerCase();
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(cleanEmail, request.password()));

			LoginDetails user = userService.findByEmail(cleanEmail);
			String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());

			AuthResponse response = new AuthResponse(
					token,
					user.getId(),
					user.getFirstName() + " " + user.getLastName(),
					user.getEmail(),
					user.getRole(),
					"Login Successful!");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(new ApiResponse("Failed", "Invalid email or password"));
		}
	}

}
