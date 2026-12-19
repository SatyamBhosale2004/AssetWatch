package com.cdac;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Marks the main class and enables component scanning under com.cdac.*
@SpringBootApplication
public class AssetWatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(AssetWatchApplication.class, args);
	}

}
