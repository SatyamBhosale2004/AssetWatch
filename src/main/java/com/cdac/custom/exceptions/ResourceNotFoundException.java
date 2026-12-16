package com.cdac.custom.exceptions;

// Thrown when a requested DB record (user, asset, assignment, repair) does not exist
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String message) {
		super(message);
	}

}
