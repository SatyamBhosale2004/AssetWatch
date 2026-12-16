package com.cdac;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.cdac.entities.Asset;
import com.cdac.entities.AssetAssignment;
import com.cdac.entities.AssetStatus;
import com.cdac.repository.AssetAssignmentRepository;
import com.cdac.repository.AssetRepository;
import com.cdac.repository.LoginDetailsRepository;
import com.cdac.repository.RepairLogRepository;

@SpringBootTest
class AssetWatchApplicationTests {

	// Field Level D.I (matches instructor's JUnit style)
	@Autowired
	private AssetRepository assetRepo;

	@Autowired
	private AssetAssignmentRepository assignmentRepo;

	@Autowired
	private RepairLogRepository repairRepo;

	@Autowired
	private LoginDetailsRepository loginRepo;

	@BeforeEach
	void setUp() {
		System.out.println("--- Starting AssetWatch Test ---");
	}

	@AfterEach
	void tearDown() {
		System.out.println("--- Finished AssetWatch Test ---");
	}

	@Test
	void contextLoads() {
		assertNotNull(assetRepo);
		assertNotNull(assignmentRepo);
		assertNotNull(repairRepo);
		System.out.println("Spring Boot context and repositories loaded successfully.");
	}

	@Test
	void testAvailableAssetsAndWarrantyRadar() {
		List<Asset> available = assetRepo.findByAssetStatusAndStatusTrue(AssetStatus.AVAILABLE);
		System.out.println("Available assets count: " + available.size());
		available.forEach(System.out::println);
		assertNotNull(available);
		assertTrue(available.stream().allMatch(a -> a.getAssetStatus() == AssetStatus.AVAILABLE));

		LocalDate today = LocalDate.now();
		List<Asset> expiring = assetRepo.findByWarrantyExpiryBetweenAndStatusTrue(today, today.plusDays(30));
		System.out.println("Expiring within 30 days: " + expiring.size());
		expiring.forEach(System.out::println);
		assertNotNull(expiring);
	}

	@Test
	void testOffboardingAndHighRepairCostAlert() {
		// Check 50% repair cost JPQL query
		List<Long> highCostAssetIds = repairRepo.findAssetIdsExceedingHalfCost();
		System.out.println("Assets exceeding 50% repair cost: " + highCostAssetIds);
		assertNotNull(highCostAssetIds);

		// Check offboarding clearance for sample employee if present
		loginRepo.findByEmailAndStatusTrue("rahul@assetwatch.com").ifPresent(user -> {
			List<AssetAssignment> pending = assignmentRepo.findByUserIdAndReturnDateIsNull(user.getId());
			System.out.println("Unreturned assets for " + user.getEmail() + ": " + pending.size());
			pending.forEach(System.out::println);
			assertNotNull(pending);
		});
	}

}
