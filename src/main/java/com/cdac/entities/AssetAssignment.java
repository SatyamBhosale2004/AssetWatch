package com.cdac.entities;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "asset_assignments")
@NoArgsConstructor
@Getter
@Setter
@ToString(exclude = { "asset", "user" }) // Avoid loading associations inside toString()
public class AssetAssignment extends BaseEntity {

	// Unidirectional Many-to-One: many assignments can belong to one asset over time
	@ManyToOne(optional = false)
	@JoinColumn(name = "asset_id", nullable = false)
	private Asset asset;

	// Unidirectional Many-to-One: many assignments can belong to one user
	@ManyToOne(optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private LoginDetails user;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@Column(name = "assign_date", nullable = false)
	private LocalDate assignDate;

	// Stays NULL while the user still holds the asset (checked during offboarding)
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@Column(name = "return_date")
	private LocalDate returnDate;

	@Column(name = "condition_note", length = 255)
	private String conditionNote;

	@Enumerated(EnumType.STRING)
	@Column(name = "assignment_status", nullable = false, length = 20)
	private AssignmentStatus assignmentStatus = AssignmentStatus.ACTIVE;

}
