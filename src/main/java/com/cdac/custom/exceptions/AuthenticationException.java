package com.cdac.custom.exceptions;

// Thrown when login credentials are invalid or user account is inactive
public class AuthenticationException extends RuntimeException {

	public AuthenticationException(String errMesg) {
		super(errMesg);
	}

}
