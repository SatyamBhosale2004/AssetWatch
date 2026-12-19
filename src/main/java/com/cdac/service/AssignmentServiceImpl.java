package com.cdac.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.custom.exceptions.InvalidAssetStateException;
import com.cdac.custom.exceptions.ResourceNotFoundException;
import com.cdac.entities.Asset;
import com.cdac.entities.AssetAssignment;
import com.cdac.entities.AssetStatus;
import com.cdac.entities.AssignmentStatus;
import com.cdac.entities.LoginDetails;
import com.cdac.repository.AssetAssignmentRepository;
import com.cdac.repository.AssetRepository;
import com.cdac.repository.LoginDetailsRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

	private final AssetAssignmentRepository assignmentRepository;
	private final AssetRepository assetRepository;
	private final LoginDetailsRepository loginDetailsRepository;

	@Override
	@Transactional
	public AssetAssignment claimAsset(Long assetId, String userEmail) {
		Asset asset = assetRepository.findByIdAndStatusTrue(assetId)
				.orElseThrow(() -> new ResourceNotFoundException("Asset not found with id: " + assetId));

		// Strict State Machine Rule: block double-allocation
		if (asset.getAssetStatus() != AssetStatus.AVAILABLE
				|| assignmentRepository.existsByAssetIdAndReturnDateIsNull(assetId)) {
			throw new InvalidAssetStateException(
					"Asset cannot be claimed because its status is " + asset.getAssetStatus());
		}

		LoginDetails user = loginDetailsRepository.findByEmailAndStatusTrue(userEmail)
				.orElseThrow(() -> new ResourceNotFoundException("Active user not found: " + userEmail));

		// Transition asset AVAILABLE -> ASSIGNED
		asset.setAssetStatus(AssetStatus.ASSIGNED);

		AssetAssignment assignment = new AssetAssignment();
		assignment.setAsset(asset);
		assignment.setUser(user);
		assignment.setAssignDate(LocalDate.now());
		assignment.setReturnDate(null);
		assignment.setConditionNote("Claimed by employee in good condition");
		assignment.setAssignmentStatus(AssignmentStatus.ACTIVE);

		return assignmentRepository.save(assignment);
	}

	@Override
	@Transactional
	public AssetAssignment returnAsset(Long assignmentId, boolean damaged, String conditionNote) {
		AssetAssignment assignment = assignmentRepository.findById(assignmentId)
				.orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + assignmentId));

		if (assignment.getAssignmentStatus() == AssignmentStatus.RETURNED || assignment.getReturnDate() != null) {
			throw new InvalidAssetStateException("This asset assignment is already returned.");
		}

		assignment.setReturnDate(LocalDate.now());
		assignment.setAssignmentStatus(AssignmentStatus.RETURNED);

		if (conditionNote != null && !conditionNote.isBlank()) {
			assignment.setConditionNote(conditionNote.trim());
		} else {
			assignment.setConditionNote(damaged ? "Returned damaged - needs repair" : "Returned in good condition");
		}

		// Transition asset ASSIGNED -> UNDER_REPAIR (if damaged) or AVAILABLE
		Asset asset = assignment.getAsset();
		asset.setAssetStatus(damaged ? AssetStatus.UNDER_REPAIR : AssetStatus.AVAILABLE);

		return assignmentRepository.save(assignment);
	}

	@Override
	public List<AssetAssignment> getMyAssignments(String userEmail) {
		LoginDetails user = loginDetailsRepository.findByEmailAndStatusTrue(userEmail)
				.orElseThrow(() -> new ResourceNotFoundException("Active user not found: " + userEmail));
		return assignmentRepository.findByUserId(user.getId());
	}

	@Override
	public List<AssetAssignment> getAllAssignments() {
		return assignmentRepository.findAllByOrderByAssignDateDesc();
	}

	@Override
	public List<AssetAssignment> checkOffboardingClearance(Long userId) {
		// Verify user exists before checking unreturned assets
		loginDetailsRepository.findById(userId)
				.filter(LoginDetails::isStatus)
				.orElseThrow(() -> new ResourceNotFoundException("Active user not found with id: " + userId));
		return assignmentRepository.findByUserIdAndReturnDateIsNull(userId);
	}

}
