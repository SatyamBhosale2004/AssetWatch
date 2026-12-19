package com.cdac.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.cdac.entities.Asset;
import com.cdac.entities.AssetStatus;
import com.cdac.service.AssetService;
import com.cdac.service.RepairService;
import com.cdac.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class DashboardController {

	private final AssetService assetService;
	private final RepairService repairService;
	private final UserService userService;

	@GetMapping("/dashboard")
	public String renderDashboard(Model model) {
		model.addAttribute("todayFormatted",
				LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")));

		// KPI metrics
		model.addAttribute("totalAssets", assetService.countTotalActiveAssets());
		model.addAttribute("availableAssets", assetService.countByAssetStatus(AssetStatus.AVAILABLE));
		model.addAttribute("assignedAssets", assetService.countByAssetStatus(AssetStatus.ASSIGNED));
		model.addAttribute("underRepairAssets", assetService.countByAssetStatus(AssetStatus.UNDER_REPAIR));
		model.addAttribute("retiredAssets", assetService.countByAssetStatus(AssetStatus.RETIRED));
		model.addAttribute("openRepairs", repairService.countOpenRepairs());

		// 30-Day Warranty Expiry Radar
		model.addAttribute("expiringAssets", assetService.getExpiringWarrantiesIn30Days());

		// 50% Repair Cost-to-Value Alert
		Set<Long> highCostIds = repairService.getHighRepairCostAssetIds();
		List<Asset> highCostAssets = assetService.getAllActiveAssets().stream()
				.filter(a -> highCostIds.contains(a.getId()))
				.toList();
		Map<Long, Double> repairTotals = repairService.getTotalRepairCostMap(
				highCostAssets.stream().map(Asset::getId).toList());
		model.addAttribute("highCostAssets", highCostAssets);
		model.addAttribute("repairTotals", repairTotals);

		// Active employees for scalable Offboarding Clearance lookup
		model.addAttribute("employees", userService.getAllActiveEmployees());

		return "dashboard";
	}

}
