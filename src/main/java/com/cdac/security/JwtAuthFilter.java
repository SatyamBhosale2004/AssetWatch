package com.cdac.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

// Runs once per request: extracts JWT from Bearer header (Postman) OR JWT_TOKEN cookie (Thymeleaf)
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

	public static final String JWT_COOKIE_NAME = "JWT_TOKEN";

	private final JwtUtils jwtUtils;
	private final CustomUserDetailsService userDetailsService;

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		String token = extractToken(request);

		if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			try {
				if (jwtUtils.validateToken(token)) {
					String email = jwtUtils.extractEmail(token);
					UserDetails userDetails = userDetailsService.loadUserByUsername(email);

					UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());
					authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

					// Mark current request as authenticated in Spring Security context
					SecurityContextHolder.getContext().setAuthentication(authToken);
				}
			} catch (Exception ignored) {
				// Leave SecurityContext empty if token/user is invalid or expired
			}
		}

		filterChain.doFilter(request, response);
	}

	// Priority 1: Authorization: Bearer <token> header; Priority 2: HttpOnly JWT_TOKEN cookie
	private String extractToken(HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");
		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			return authHeader.substring(7);
		}

		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie cookie : cookies) {
				if (JWT_COOKIE_NAME.equals(cookie.getName())) {
					return cookie.getValue();
				}
			}
		}
		return null;
	}

}
