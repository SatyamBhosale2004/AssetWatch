package com.cdac.custom.exceptions;

// Thrown when an asset lifecycle transition violates state rules (e.g. double allocation, editing retired asset)
public class InvalidAssetStateException extends RuntimeException {

	public InvalidAssetStateException(String message) {
		super(message);
	}

}
