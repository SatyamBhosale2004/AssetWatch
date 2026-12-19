package com.cdac.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.cdac.entities.RepairLog;

public interface RepairService {

	List<RepairLog> getAllRepairs();

	RepairLog getRepairById(Long id);

	RepairLog logRepair(Long assetId, RepairLog repairLog);

	RepairLog updateRepair(Long id, RepairLog updated, boolean retireAsset);

	String deleteRepair(Long id);

	Set<Long> getHighRepairCostAssetIds();

	Map<Long, Double> getTotalRepairCostMap(List<Long> assetIds);

	Double getTotalRepairCost(Long assetId);

	long countOpenRepairs();

}
