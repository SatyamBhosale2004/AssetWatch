package com.cdac.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdac.entities.AssetAssignment;
import com.cdac.entities.LoginDetails;
import com.cdac.service.AssetService;
import com.cdac.service.AssignmentService;
import com.cdac.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AssignmentController {

	private final AssetService assetService;
	private final AssignmentService assignmentService;
	private final UserService userService;

	// User Portal: View and search AVAILABLE assets
	@GetMapping("/user/assets")
	public String viewAvailableAssets(@RequestParam(required = false) String keyword, Model model) {
		model.addAttribute("assets", assetService.getAvailableAssets(keyword));
		model.addAttribute("keyword", keyword);
		return "assignment/user-assets";
	}

	// User Action: Claim an AVAILABLE asset
	@PostMapping("/assignments/claim/{assetId}")
	public String claimAsset(
			@PathVariable Long assetId,
			Authentication authentication,
			RedirectAttributes redirectAttributes) {
		try {
			assignmentService.claimAsset(assetId, authentication.getName());
			redirectAttributes.addFlashAttribute("msg", "Asset claimed successfully! It is now in your custody.");
			return "redirect:/assignments/my-assets";
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
			return "redirect:/user/assets";
		}
	}

	// User Own Records: View only logged-in user's assigned assets & history
	@GetMapping("/assignments/my-assets")
	public String viewMyAssets(Authentication authentication, Model model) {
		model.addAttribute("assignments", assignmentService.getMyAssignments(authentication.getName()));
		return "assignment/my-assets";
	}

	// Admin Custody Audit Trail
	@GetMapping("/assignments/history")
	public String viewCustodyHistory(Model model) {
		model.addAttribute("assignments", assignmentService.getAllAssignments());
		model.addAttribute("employees", userService.getAllActiveEmployees());
		return "assignment/history";
	}

	// Admin Action: Return an asset (good -> AVAILABLE, damaged -> UNDER_REPAIR)
	@PostMapping("/assignments/return/{assignmentId}")
	public String returnAsset(
			@PathVariable Long assignmentId,
			@RequestParam(defaultValue = "false") boolean damaged,
			@RequestParam(required = false) String conditionNote,
			RedirectAttributes redirectAttributes) {
		try {
			assignmentService.returnAsset(assignmentId, damaged, conditionNote);
			redirectAttributes.addFlashAttribute("msg",
					damaged ? "Asset returned as DAMAGED and moved to UNDER_REPAIR."
							: "Asset returned in good condition and marked AVAILABLE.");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/assignments/history";
	}

	// Admin Scalable Offboarding Search (supports searchable datalist/text input by name or email)
	@GetMapping("/assignments/offboard/search")
	public String searchOffboardingClearance(
			@RequestParam(required = false) String query,
			@RequestParam(defaultValue = "history") String source,
			RedirectAttributes redirectAttributes) {
		String fallbackRedirect = "dashboard".equals(source) ? "redirect:/dashboard" : "redirect:/assignments/history";
		if (query == null || query.isBlank()) {
			redirectAttributes.addFlashAttribute("error", "Please enter or select an employee name or email.");
			return fallbackRedirect;
		}

		String term = query.trim().toLowerCase();
		List<LoginDetails> employees = userService.getAllActiveEmployees();

		LoginDetails match = employees.stream()
				.filter(emp -> emp.getEmail().equalsIgnoreCase(term))
				.findFirst()
				.orElseGet(() -> employees.stream()
						.filter(emp -> {
							String fullName = (emp.getFirstName() + " " + emp.getLastName()).toLowerCase();
							return fullName.contains(term) || emp.getEmail().toLowerCase().contains(term);
						})
						.findFirst()
						.orElse(null));

		if (match == null) {
			redirectAttributes.addFlashAttribute("error", "No active employee found matching: " + query);
			return fallbackRedirect;
		}
		return "redirect:/assignments/offboard/" + match.getId();
	}

	// Admin Offboarding Clearance Checker (CLEARED vs BLOCKED)
	@GetMapping("/assignments/offboard/{userId}")
	public String checkOffboardingClearance(@PathVariable Long userId, Model model) {
		LoginDetails employee = userService.findById(userId);
		List<AssetAssignment> unreturnedAssets = assignmentService.checkOffboardingClearance(userId);

		model.addAttribute("employee", employee);
		model.addAttribute("unreturnedAssets", unreturnedAssets);
		model.addAttribute("cleared", unreturnedAssets.isEmpty());
		model.addAttribute("employees", userService.getAllActiveEmployees());
		return "assignment/offboard";
	}

}
