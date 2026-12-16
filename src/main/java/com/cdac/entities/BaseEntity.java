package com.cdac.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// Shares common primary key and audit columns with all child entity tables
@MappedSuperclass
@Getter
@Setter
@ToString
public abstract class BaseEntity {

	@Id // Primary key
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment in MySQL
	@Column
	private Long id;

	@CreationTimestamp // Automatically set once when row is inserted
	@Column(name = "created_on")
	private LocalDate createdOn;

	@UpdateTimestamp // Automatically updated whenever row is modified
	@Column(name = "last_updated")
	private LocalDateTime lastUpdated;

}
