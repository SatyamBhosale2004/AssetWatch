package com.cdac.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cdac.entities.RepairLog;
import com.cdac.entities.RepairStatus;

public interface RepairLogRepository extends JpaRepository<RepairLog, Long> {

	// Repair history for a specific asset
	List<RepairLog> findByAssetId(Long assetId);

	// All repair tickets (newest first)
	List<RepairLog> findAllByOrderBySentDateDesc();

	// Count open/in-progress tickets for dashboard KPI
	long countByRepairStatusNot(RepairStatus status);

	// Total repair cost spent on one asset (JPQL SUM)
	@Query("SELECT COALESCE(SUM(r.repairCost), 0) FROM RepairLog r WHERE r.asset.id = :assetId")
	Double getTotalRepairCostByAssetId(@Param("assetId") Long assetId);

	// 50% Replace-vs-Repair Alert: IDs of active assets whose cumulative repair cost > 50% of purchase cost
	@Query("SELECT r.asset.id FROM RepairLog r WHERE r.asset.status = true "
			+ "GROUP BY r.asset.id, r.asset.cost HAVING SUM(r.repairCost) > (r.asset.cost * 0.5)")
	List<Long> findAssetIdsExceedingHalfCost();

}
