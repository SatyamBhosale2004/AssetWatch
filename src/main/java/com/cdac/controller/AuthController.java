package com.cdac.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cdac.entities.Department;
import com.cdac.entities.LoginDetails;
import com.cdac.entities.Role;
import com.cdac.security.JwtAuthFilter;
import com.cdac.security.JwtUtils;
import com.cdac.service.UserService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final JwtUtils jwtUtils;
	private final UserService userService;

	@GetMapping("/")
	public String home() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
			boolean isAdmin = auth.getAuthorities().stream()
					.anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
			return isAdmin ? "redirect:/dashboard" : "redirect:/user/assets";
		}
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String renderLoginPage() {
		return "login";
	}

	@PostMapping("/login")
	public String processLogin(
			@RequestParam String email,
			@RequestParam String password,
			HttpServletResponse response,
			Model model) {
		try {
			String cleanEmail = email.trim().toLowerCase();
			// Verify credentials via Spring Security AuthenticationManager + BCrypt
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(cleanEmail, password));

			LoginDetails user = userService.findByEmail(cleanEmail);
			String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());

			// Store JWT in HttpOnly cookie for Thymeleaf browser navigation
			Cookie jwtCookie = new Cookie(JwtAuthFilter.JWT_COOKIE_NAME, token);
			jwtCookie.setHttpOnly(true);
			jwtCookie.setPath("/");
			jwtCookie.setMaxAge(24 * 60 * 60); // 1 day
			response.addCookie(jwtCookie);

			return user.getRole() == Role.ROLE_ADMIN ? "redirect:/dashboard" : "redirect:/user/assets";
		} catch (Exception e) {
			model.addAttribute("error", "Invalid email or password.");
			return "login";
		}
	}

	@GetMapping("/signup")
	public String renderSignupPage(Model model) {
		model.addAttribute("user", new LoginDetails());
		model.addAttribute("departments", Department.values());
		return "signup";
	}

	@PostMapping("/signup")
	public String processSignup(
			@ModelAttribute("user") @Valid LoginDetails user,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("departments", Department.values());
			return "signup";
		}
		try {
			userService.registerUser(user);
			redirectAttributes.addFlashAttribute("msg", "Account created successfully. Please sign in.");
			return "redirect:/login";
		} catch (DataIntegrityViolationException e) {
			model.addAttribute("error", "Email already exists. Please use a different email.");
			model.addAttribute("departments", Department.values());
			return "signup";
		} catch (Exception e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("departments", Department.values());
			return "signup";
		}
	}

	@GetMapping("/logout")
	public String logout(HttpServletResponse response) {
		// Clear JWT_TOKEN cookie
		Cookie jwtCookie = new Cookie(JwtAuthFilter.JWT_COOKIE_NAME, "");
		jwtCookie.setHttpOnly(true);
		jwtCookie.setPath("/");
		jwtCookie.setMaxAge(0);
		response.addCookie(jwtCookie);
		return "redirect:/login?logout";
	}

}
