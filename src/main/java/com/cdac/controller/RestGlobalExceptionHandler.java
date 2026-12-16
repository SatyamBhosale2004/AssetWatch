package com.cdac.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.cdac.custom.exceptions.AuthenticationException;
import com.cdac.custom.exceptions.InvalidAssetStateException;
import com.cdac.custom.exceptions.ResourceNotFoundException;
import com.cdac.dtos.ApiResponse;

// Centralized JSON error handling scoped strictly to REST controllers
@RestControllerAdvice(assignableTypes = { AuthRestController.class, AssetRestController.class })
public class RestGlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse> handleNotFound(ResourceNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(new ApiResponse("Failed", e.getMessage()));
	}

	@ExceptionHandler(InvalidAssetStateException.class)
	public ResponseEntity<ApiResponse> handleInvalidState(InvalidAssetStateException e) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new ApiResponse("Failed", e.getMessage()));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiResponse> handleDuplicateKey(DataIntegrityViolationException e) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new ApiResponse("Failed", "Duplicate value: record already exists."));
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ApiResponse> handleAuth(AuthenticationException e) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(new ApiResponse("Failed", e.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException e) {
		Map<String, String> fieldErrors = new HashMap<>();
		e.getBindingResult().getFieldErrors()
				.forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));

		Map<String, Object> body = new HashMap<>();
		body.put("status", "Failed");
		body.put("message", "Validation failed");
		body.put("errors", fieldErrors);
		return ResponseEntity.badRequest().body(body);
	}

}
