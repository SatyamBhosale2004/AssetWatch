package com.cdac.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.entities.Asset;
import com.cdac.entities.AssetStatus;

public interface AssetRepository extends JpaRepository<Asset, Long> {

	List<Asset> findByStatusTrue();


	Optional<Asset> findByIdAndStatusTrue(Long id);


	boolean existsBySerialNo(String serialNo);

	boolean existsBySerialNoIgnoreCase(String serialNo);

	List<Asset> findByAssetStatusAndStatusTrue(AssetStatus assetStatus);


	List<Asset> findByAssetNameContainingIgnoreCaseAndStatusTrue(String keyword);


	List<Asset> findByAssetNameContainingIgnoreCaseAndAssetStatusAndStatusTrue(String keyword, AssetStatus assetStatus);


	List<Asset> findByWarrantyExpiryBetweenAndStatusTrue(LocalDate startDate, LocalDate endDate);


	long countByStatusTrue();

	long countByAssetStatusAndStatusTrue(AssetStatus assetStatus);

}
