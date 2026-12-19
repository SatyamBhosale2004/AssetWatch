package com.cdac.service;

import java.util.List;

import com.cdac.entities.AssetAssignment;

public interface AssignmentService {

	AssetAssignment claimAsset(Long assetId, String userEmail);

	AssetAssignment returnAsset(Long assignmentId, boolean damaged, String conditionNote);

	List<AssetAssignment> getMyAssignments(String userEmail);

	List<AssetAssignment> getAllAssignments();

	List<AssetAssignment> checkOffboardingClearance(Long userId);

}
