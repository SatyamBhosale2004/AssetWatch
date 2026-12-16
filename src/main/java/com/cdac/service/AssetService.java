package com.cdac.service;

import java.util.List;

import com.cdac.entities.Asset;
import com.cdac.entities.AssetStatus;

public interface AssetService {

	List<Asset> getAllActiveAssets();

	List<Asset> searchActiveAssets(String keyword);

	List<Asset> getAvailableAssets(String keyword);

	List<Asset> getRepairableAssets();

	Asset getActiveAssetById(Long id);

	Asset createAsset(Asset asset);

	Asset updateAsset(Long id, Asset updated);

	String softDeleteAsset(Long id);

	List<Asset> getExpiringWarrantiesIn30Days();

	long countTotalActiveAssets();

	long countByAssetStatus(AssetStatus status);

}
