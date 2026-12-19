package com.cdac.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.entities.AssetAssignment;

public interface AssetAssignmentRepository extends JpaRepository<AssetAssignment, Long> {

	// Own records for logged-in user (/assignments/my-assets)
	List<AssetAssignment> findByUserId(Long userId);

	// Offboarding Clearance Checker: non-empty list means user still holds unreturned assets
	List<AssetAssignment> findByUserIdAndReturnDateIsNull(Long userId);

	// Extra safety check against double-allocation
	boolean existsByAssetIdAndReturnDateIsNull(Long assetId);

	// Admin full custody audit trail (newest first)
	List<AssetAssignment> findAllByOrderByAssignDateDesc();

}
