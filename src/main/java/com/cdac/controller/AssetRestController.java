package com.cdac.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cdac.dtos.ApiResponse;
import com.cdac.entities.Asset;
import com.cdac.service.AssetService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// Minimal REST CRUD controller for 1 entity (Assets) for Postman testing
@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetRestController {

	private final AssetService assetService;

	@GetMapping
	public ResponseEntity<List<Asset>> getAllActiveAssets() {
		return ResponseEntity.ok(assetService.getAllActiveAssets());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Asset> getAssetById(@PathVariable Long id) {
		return ResponseEntity.ok(assetService.getActiveAssetById(id));
	}

	@PostMapping
	public ResponseEntity<Asset> createAsset(@Valid @RequestBody Asset asset) {
		return ResponseEntity.status(HttpStatus.CREATED).body(assetService.createAsset(asset));
	}

	@PutMapping("/{id}")
	public ResponseEntity<Asset> updateAsset(@PathVariable Long id, @Valid @RequestBody Asset asset) {
		return ResponseEntity.ok(assetService.updateAsset(id, asset));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse> deleteAsset(@PathVariable Long id) {
		return ResponseEntity.ok(new ApiResponse("Success", assetService.softDeleteAsset(id)));
	}

}
