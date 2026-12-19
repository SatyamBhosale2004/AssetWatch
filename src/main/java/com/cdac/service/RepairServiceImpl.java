package com.cdac.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.custom.exceptions.InvalidAssetStateException;
import com.cdac.custom.exceptions.ResourceNotFoundException;
import com.cdac.entities.Asset;
import com.cdac.entities.AssetStatus;
import com.cdac.entities.RepairLog;
import com.cdac.entities.RepairStatus;
import com.cdac.repository.AssetRepository;
import com.cdac.repository.RepairLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RepairServiceImpl implements RepairService {

	private final RepairLogRepository repairLogRepository;
	private final AssetRepository assetRepository;

	@Override
	public List<RepairLog> getAllRepairs() {
		return repairLogRepository.findAllByOrderBySentDateDesc();
	}

	@Override
	public RepairLog getRepairById(Long id) {
		return repairLogRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Repair ticket not found with id: " + id));
	}

	@Override
	@Transactional
	public RepairLog logRepair(Long assetId, RepairLog repairLog) {
		Asset asset = assetRepository.findByIdAndStatusTrue(assetId)
				.orElseThrow(() -> new ResourceNotFoundException("Asset not found with id: " + assetId));

		// State Machine Rule: Only AVAILABLE or UNDER_REPAIR assets can be sent to repair
		if (asset.getAssetStatus() == AssetStatus.ASSIGNED || asset.getAssetStatus() == AssetStatus.RETIRED) {
			throw new InvalidAssetStateException(
					"Cannot log repair for an asset with status " + asset.getAssetStatus());
		}

		// Transition asset to UNDER_REPAIR
		asset.setAssetStatus(AssetStatus.UNDER_REPAIR);

		repairLog.setAsset(asset);
		if (repairLog.getRepairStatus() == null) {
			repairLog.setRepairStatus(RepairStatus.OPEN);
		}
		return repairLogRepository.save(repairLog);
	}

	@Override
	@Transactional
	public RepairLog updateRepair(Long id, RepairLog updated, boolean retireAsset) {
		RepairLog existing = getRepairById(id);

		existing.setIssue(updated.getIssue());
		existing.setVendorName(updated.getVendorName());
		existing.setVendorContact(updated.getVendorContact());
		existing.setSentDate(updated.getSentDate());
		existing.setRepairCost(updated.getRepairCost());
		existing.setRepairStatus(updated.getRepairStatus());

		Asset asset = existing.getAsset();
		if (updated.getRepairStatus() == RepairStatus.RESOLVED) {
			existing.setResolveDate(
					updated.getResolveDate() != null ? updated.getResolveDate() : LocalDate.now());
			// State Machine Rule: Resolved repair returns asset to AVAILABLE or RETIRED
			asset.setAssetStatus(retireAsset ? AssetStatus.RETIRED : AssetStatus.AVAILABLE);
		} else {
			existing.setResolveDate(null);
			asset.setAssetStatus(AssetStatus.UNDER_REPAIR);
		}

		return repairLogRepository.save(existing);
	}

	@Override
	@Transactional
	public String deleteRepair(Long id) {
		RepairLog repair = getRepairById(id);
		Asset asset = repair.getAsset();
		repairLogRepository.delete(repair);

		// If no other open/in-progress tickets remain and asset was UNDER_REPAIR, return it to AVAILABLE
		if (asset.getAssetStatus() == AssetStatus.UNDER_REPAIR) {
			boolean stillHasOpenRepair = repairLogRepository.findByAssetId(asset.getId()).stream()
					.anyMatch(r -> r.getRepairStatus() != RepairStatus.RESOLVED);
			if (!stillHasOpenRepair) {
				asset.setAssetStatus(AssetStatus.AVAILABLE);
			}
		}
		return "Repair ticket deleted successfully.";
	}

	@Override
	public Set<Long> getHighRepairCostAssetIds() {
		return new HashSet<>(repairLogRepository.findAssetIdsExceedingHalfCost());
	}

	@Override
	public Map<Long, Double> getTotalRepairCostMap(List<Long> assetIds) {
		Map<Long, Double> totals = new HashMap<>();
		for (Long assetId : assetIds) {
			totals.put(assetId, getTotalRepairCost(assetId));
		}
		return totals;
	}

	@Override
	public Double getTotalRepairCost(Long assetId) {
		return repairLogRepository.getTotalRepairCostByAssetId(assetId);
	}

	@Override
	public long countOpenRepairs() {
		return repairLogRepository.countByRepairStatusNot(RepairStatus.RESOLVED);
	}

}
