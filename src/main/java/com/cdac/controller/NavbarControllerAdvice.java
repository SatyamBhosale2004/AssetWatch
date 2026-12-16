package com.cdac.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.cdac.entities.LoginDetails;
import com.cdac.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

// Adds logged-in user details, role flag, and current path to all Thymeleaf views
@ControllerAdvice(assignableTypes = {
		AuthController.class,
		DashboardController.class,
		AssetController.class,
		RepairController.class,
		AssignmentController.class
})
@RequiredArgsConstructor
public class NavbarControllerAdvice {

	private final UserService userService;

	@ModelAttribute
	public void addAuthAttributes(HttpServletRequest request, Model model) {
		model.addAttribute("currentPath", request.getRequestURI());

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		boolean isLoggedIn = auth != null
				&& auth.isAuthenticated()
				&& !(auth instanceof AnonymousAuthenticationToken);

		model.addAttribute("isLoggedIn", isLoggedIn);
		if (isLoggedIn) {
			String email = auth.getName();
			model.addAttribute("currentUserEmail", email);
			boolean isAdmin = auth.getAuthorities().stream()
					.anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
			model.addAttribute("isAdmin", isAdmin);

			try {
				LoginDetails user = userService.findByEmail(email);
				model.addAttribute("currentUserName", user.getFirstName() + " " + user.getLastName());
			} catch (Exception e) {
				model.addAttribute("currentUserName", isAdmin ? "Admin" : email);
			}
		} else {
			model.addAttribute("isAdmin", false);
			model.addAttribute("currentUserName", "");
		}
	}

}
