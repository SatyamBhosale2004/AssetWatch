package com.cdac.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.custom.exceptions.InvalidAssetStateException;
import com.cdac.custom.exceptions.ResourceNotFoundException;
import com.cdac.entities.Asset;
import com.cdac.entities.AssetStatus;
import com.cdac.repository.AssetRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AssetServiceImpl implements AssetService {

	private final AssetRepository assetRepository;

	@Override
	public List<Asset> getAllActiveAssets() {
		return assetRepository.findByStatusTrue();
	}

	@Override
	public List<Asset> searchActiveAssets(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			return getAllActiveAssets();
		}
		return assetRepository.findByAssetNameContainingIgnoreCaseAndStatusTrue(keyword.trim());
	}

	@Override
	public List<Asset> getAvailableAssets(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			return assetRepository.findByAssetStatusAndStatusTrue(AssetStatus.AVAILABLE);
		}
		return assetRepository.findByAssetNameContainingIgnoreCaseAndAssetStatusAndStatusTrue(
				keyword.trim(), AssetStatus.AVAILABLE);
	}

	@Override
	public List<Asset> getRepairableAssets() {
		List<Asset> repairable = new ArrayList<>();
		repairable.addAll(assetRepository.findByAssetStatusAndStatusTrue(AssetStatus.AVAILABLE));
		repairable.addAll(assetRepository.findByAssetStatusAndStatusTrue(AssetStatus.UNDER_REPAIR));
		return repairable;
	}

	@Override
	public Asset getActiveAssetById(Long id) {
		return assetRepository.findByIdAndStatusTrue(id)
				.orElseThrow(() -> new ResourceNotFoundException("Asset not found with id: " + id));
	}

	@Override
	@Transactional
	public Asset createAsset(Asset asset) {
		String cleanSerial = asset.getSerialNo().trim();
		if (assetRepository.existsBySerialNoIgnoreCase(cleanSerial)) {
			throw new InvalidAssetStateException("Serial number already exists.");
		}
		asset.setSerialNo(cleanSerial);
		// New assets always enter lifecycle as AVAILABLE
		asset.setAssetStatus(AssetStatus.AVAILABLE);
		asset.setStatus(true);
		return assetRepository.save(asset);
	}

	@Override
	@Transactional
	public Asset updateAsset(Long id, Asset updated) {
		Asset existing = getActiveAssetById(id);

		// State Machine Rule: RETIRED assets are permanently locked
		if (existing.getAssetStatus() == AssetStatus.RETIRED) {
			throw new InvalidAssetStateException("Retired assets cannot be edited.");
		}

		// Prevent duplicate serial number if changed
		String cleanSerial = updated.getSerialNo().trim();
		if (!existing.getSerialNo().equalsIgnoreCase(cleanSerial)
				&& assetRepository.existsBySerialNoIgnoreCase(cleanSerial)) {
			throw new InvalidAssetStateException("Serial number already exists.");
		}

		// State Machine Rule: Validate status transition if changed
		AssetStatus nextStatus = updated.getAssetStatus();
		if (nextStatus != null && nextStatus != existing.getAssetStatus()) {
			if (existing.getAssetStatus() == AssetStatus.ASSIGNED) {
				throw new InvalidAssetStateException(
						"Cannot change status of an ASSIGNED asset directly; return it via Custody History first.");
			}
			if (nextStatus == AssetStatus.ASSIGNED) {
				throw new InvalidAssetStateException(
						"Use the Claim/Assignment workflow to mark an asset as ASSIGNED.");
			}
			existing.setAssetStatus(nextStatus);
		}

		existing.setAssetName(updated.getAssetName().trim());
		existing.setSerialNo(cleanSerial);
		existing.setCategory(updated.getCategory());
		existing.setCost(updated.getCost());
		existing.setPurchaseDate(updated.getPurchaseDate());
		existing.setWarrantyExpiry(updated.getWarrantyExpiry());

		return assetRepository.save(existing);
	}

	@Override
	@Transactional
	public String softDeleteAsset(Long id) {
		Asset existing = getActiveAssetById(id);
		// State Machine Rule: Cannot delete an asset currently assigned to a user
		if (existing.getAssetStatus() == AssetStatus.ASSIGNED) {
			throw new InvalidAssetStateException("Cannot delete an ASSIGNED asset. Return it first.");
		}
		existing.setStatus(false);
		return "Asset soft-deleted successfully.";
	}

	@Override
	public List<Asset> getExpiringWarrantiesIn30Days() {
		LocalDate today = LocalDate.now();
		return assetRepository.findByWarrantyExpiryBetweenAndStatusTrue(today, today.plusDays(30));
	}

	@Override
	public long countTotalActiveAssets() {
		return assetRepository.countByStatusTrue();
	}

	@Override
	public long countByAssetStatus(AssetStatus status) {
		return assetRepository.countByAssetStatusAndStatusTrue(status);
	}

}
