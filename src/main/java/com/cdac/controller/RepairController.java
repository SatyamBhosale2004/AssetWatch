package com.cdac.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdac.entities.RepairLog;
import com.cdac.entities.RepairStatus;
import com.cdac.service.AssetService;
import com.cdac.service.RepairService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/repairs")
@RequiredArgsConstructor
public class RepairController {

	private final RepairService repairService;
	private final AssetService assetService;

	@GetMapping("/list")
	public String listRepairs(Model model) {
		List<RepairLog> repairs = repairService.getAllRepairs();
		List<Long> assetIds = repairs.stream().map(r -> r.getAsset().getId()).distinct().toList();

		model.addAttribute("repairs", repairs);
		model.addAttribute("highCostAssetIds", repairService.getHighRepairCostAssetIds());
		model.addAttribute("repairTotals", repairService.getTotalRepairCostMap(assetIds));
		return "repair/list";
	}

	@GetMapping("/add")
	public String renderAddForm(@RequestParam(required = false) Long assetId, Model model) {
		RepairLog repair = new RepairLog();
		repair.setSentDate(LocalDate.now());
		model.addAttribute("repair", repair);
		model.addAttribute("assets", assetService.getRepairableAssets());
		model.addAttribute("selectedAssetId", assetId);
		return "repair/add";
	}

	@PostMapping("/add")
	public String processAddForm(
			@RequestParam Long assetId,
			@ModelAttribute("repair") @Valid RepairLog repair,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("assets", assetService.getRepairableAssets());
			model.addAttribute("selectedAssetId", assetId);
			return "repair/add";
		}
		try {
			repairService.logRepair(assetId, repair);
			redirectAttributes.addFlashAttribute("msg", "Repair ticket logged. Asset status set to UNDER_REPAIR.");
			return "redirect:/repairs/list";
		} catch (Exception e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("assets", assetService.getRepairableAssets());
			model.addAttribute("selectedAssetId", assetId);
			return "repair/add";
		}
	}

	@GetMapping("/edit/{id}")
	public String renderEditForm(@PathVariable Long id, Model model) {
		RepairLog repair = repairService.getRepairById(id);
		double totalRepairCost = repairService.getTotalRepairCost(repair.getAsset().getId());
		boolean exceedsHalfCost = totalRepairCost > (repair.getAsset().getCost() * 0.5);

		model.addAttribute("repair", repair);
		model.addAttribute("statuses", RepairStatus.values());
		model.addAttribute("totalRepairCost", totalRepairCost);
		model.addAttribute("exceedsHalfCost", exceedsHalfCost);
		return "repair/edit";
	}

	@PostMapping("/edit/{id}")
	public String processEditForm(
			@PathVariable Long id,
			@ModelAttribute("repair") @Valid RepairLog repair,
			BindingResult bindingResult,
			@RequestParam(defaultValue = "false") boolean retireAsset,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			RepairLog existing = repairService.getRepairById(id);
			repair.setId(id);
			repair.setAsset(existing.getAsset());
			double totalRepairCost = repairService.getTotalRepairCost(existing.getAsset().getId());
			model.addAttribute("statuses", RepairStatus.values());
			model.addAttribute("totalRepairCost", totalRepairCost);
			model.addAttribute("exceedsHalfCost", totalRepairCost > (existing.getAsset().getCost() * 0.5));
			return "repair/edit";
		}
		repairService.updateRepair(id, repair, retireAsset);
		redirectAttributes.addFlashAttribute("msg", "Repair ticket updated successfully.");
		return "redirect:/repairs/list";
	}

	@GetMapping("/delete/{id}")
	public String deleteRepair(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		redirectAttributes.addFlashAttribute("msg", repairService.deleteRepair(id));
		return "redirect:/repairs/list";
	}

}
