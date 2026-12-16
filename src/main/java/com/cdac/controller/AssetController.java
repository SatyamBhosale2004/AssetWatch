package com.cdac.controller;

import org.springframework.dao.DataIntegrityViolationException;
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

import com.cdac.custom.exceptions.InvalidAssetStateException;
import com.cdac.entities.Asset;
import com.cdac.entities.AssetCategory;
import com.cdac.entities.AssetStatus;
import com.cdac.service.AssetService;
import com.cdac.service.RepairService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/assets")
@RequiredArgsConstructor
public class AssetController {

	private final AssetService assetService;
	private final RepairService repairService;

	@GetMapping("/list")
	public String listAssets(@RequestParam(required = false) String keyword, Model model) {
		model.addAttribute("assets", assetService.searchActiveAssets(keyword));
		model.addAttribute("keyword", keyword);
		model.addAttribute("highCostAssetIds", repairService.getHighRepairCostAssetIds());
		return "asset/list";
	}

	@GetMapping("/add")
	public String renderAddForm(Model model) {
		model.addAttribute("asset", new Asset());
		model.addAttribute("categories", AssetCategory.values());
		return "asset/add";
	}

	@PostMapping("/add")
	public String processAddForm(
			@ModelAttribute("asset") @Valid Asset asset,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("categories", AssetCategory.values());
			return "asset/add";
		}
		try {
			assetService.createAsset(asset);
			redirectAttributes.addFlashAttribute("msg", "Asset added successfully.");
			return "redirect:/assets/list";
		} catch (InvalidAssetStateException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("categories", AssetCategory.values());
			return "asset/add";
		} catch (DataIntegrityViolationException e) {
			model.addAttribute("error", "Serial number already exists.");
			model.addAttribute("categories", AssetCategory.values());
			return "asset/add";
		}
	}

	@GetMapping("/edit/{id}")
	public String renderEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		Asset asset = assetService.getActiveAssetById(id);
		if (asset.getAssetStatus() == AssetStatus.RETIRED) {
			redirectAttributes.addFlashAttribute("error", "Retired assets cannot be edited.");
			return "redirect:/assets/list";
		}
		model.addAttribute("asset", asset);
		model.addAttribute("categories", AssetCategory.values());
		model.addAttribute("statuses", AssetStatus.values());
		return "asset/edit";
	}

	@PostMapping("/edit/{id}")
	public String processEditForm(
			@PathVariable Long id,
			@ModelAttribute("asset") @Valid Asset asset,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			asset.setId(id);
			model.addAttribute("categories", AssetCategory.values());
			model.addAttribute("statuses", AssetStatus.values());
			return "asset/edit";
		}
		try {
			assetService.updateAsset(id, asset);
			redirectAttributes.addFlashAttribute("msg", "Asset updated successfully.");
			return "redirect:/assets/list";
		} catch (InvalidAssetStateException e) {
			asset.setId(id);
			model.addAttribute("error", e.getMessage());
			model.addAttribute("categories", AssetCategory.values());
			model.addAttribute("statuses", AssetStatus.values());
			return "asset/edit";
		} catch (DataIntegrityViolationException e) {
			asset.setId(id);
			model.addAttribute("error", "Serial number already exists.");
			model.addAttribute("categories", AssetCategory.values());
			model.addAttribute("statuses", AssetStatus.values());
			return "asset/edit";
		}
	}

	@GetMapping("/delete/{id}")
	public String softDeleteAsset(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			redirectAttributes.addFlashAttribute("msg", assetService.softDeleteAsset(id));
		} catch (InvalidAssetStateException e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/assets/list";
	}

}
