package com.cdac.dtos;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Standard API response wrapper (mirrors instructor's day10-data ApiResponse)
@Getter
@Setter
@NoArgsConstructor
public class ApiResponse {

	private String status;
	private LocalDateTime timeStamp;
	private String message;

	public ApiResponse(String status, String message) {
		super();
		this.status = status;
		this.message = message;
		this.timeStamp = LocalDateTime.now();
	}

}
