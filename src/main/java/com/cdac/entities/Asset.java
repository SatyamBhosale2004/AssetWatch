package com.cdac.entities;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "assets")
@NoArgsConstructor
@Getter
@Setter
@ToString
public class Asset extends BaseEntity {

	@NotBlank(message = "Asset name is required")
	@Column(name = "asset_name", nullable = false, length = 100)
	private String assetName;

	@NotBlank(message = "Serial number is required")
	@Column(name = "serial_no", nullable = false, unique = true, length = 60)
	private String serialNo;

	@NotNull(message = "Please select a category")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private AssetCategory category;

	@NotNull(message = "Cost is required")
	@Min(value = 1, message = "Cost must be at least 1")
	@Column(nullable = false)
	private Double cost;

	@NotNull(message = "Purchase date is required")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // Binds HTML <input type="date"> yyyy-MM-dd
	@Column(name = "purchase_date", nullable = false)
	private LocalDate purchaseDate;

	@NotNull(message = "Warranty expiry date is required")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@Column(name = "warranty_expiry", nullable = false)
	private LocalDate warrantyExpiry;

	@Enumerated(EnumType.STRING)
	@Column(name = "asset_status", nullable = false, length = 20)
	private AssetStatus assetStatus = AssetStatus.AVAILABLE;

	// Soft delete flag: true = active record, false = soft-deleted
	private boolean status = true;

}
