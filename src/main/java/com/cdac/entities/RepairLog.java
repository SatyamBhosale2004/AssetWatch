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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "repair_logs")
@NoArgsConstructor
@Getter
@Setter
@ToString(exclude = "asset") // Avoid loading association inside toString()
public class RepairLog extends BaseEntity {

	// Unidirectional Many-to-One: one asset can have multiple repair tickets
	@ManyToOne(optional = false)
	@JoinColumn(name = "asset_id", nullable = false)
	private Asset asset;

	@NotBlank(message = "Issue is required")
	@Column(nullable = false, length = 255)
	private String issue;

	@NotBlank(message = "Vendor name is required")
	@Column(name = "vendor_name", nullable = false, length = 100)
	private String vendorName;

	@NotBlank(message = "Vendor contact is required")
	@Column(name = "vendor_contact", nullable = false, length = 50)
	private String vendorContact;

	@NotNull(message = "Sent date is required")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@Column(name = "sent_date", nullable = false)
	private LocalDate sentDate;

	// Stays NULL until the repair is resolved
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@Column(name = "resolve_date")
	private LocalDate resolveDate;

	@NotNull(message = "Repair cost is required")
	@Min(value = 0, message = "Repair cost cannot be negative")
	@Column(name = "repair_cost", nullable = false)
	private Double repairCost = 0.0;

	@Enumerated(EnumType.STRING)
	@Column(name = "repair_status", nullable = false, length = 20)
	private RepairStatus repairStatus = RepairStatus.OPEN;

}
