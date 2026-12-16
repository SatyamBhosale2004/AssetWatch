package com.cdac.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.entities.Asset;
import com.cdac.entities.AssetStatus;

public interface AssetRepository extends JpaRepository<Asset, Long> {

	// Fetch all active (non-deleted) assets
	List<Asset> findByStatusTrue();

	// Fetch a single active asset by id
	Optional<Asset> findByIdAndStatusTrue(Long id);

	// Check duplicate serial number
	boolean existsBySerialNo(String serialNo);

	boolean existsBySerialNoIgnoreCase(String serialNo);

	// Fetch active assets matching a specific lifecycle state (e.g. AVAILABLE)
	List<Asset> findByAssetStatusAndStatusTrue(AssetStatus assetStatus);

	// Admin search on active assets
	List<Asset> findByAssetNameContainingIgnoreCaseAndStatusTrue(String keyword);

	// Employee portal search on AVAILABLE active assets
	List<Asset> findByAssetNameContainingIgnoreCaseAndAssetStatusAndStatusTrue(String keyword, AssetStatus assetStatus);

	// Dashboard 30-Day Warranty Expiry Radar
	List<Asset> findByWarrantyExpiryBetweenAndStatusTrue(LocalDate startDate, LocalDate endDate);

	// Dashboard KPI counts
	long countByStatusTrue();

	long countByAssetStatusAndStatusTrue(AssetStatus assetStatus);

}
