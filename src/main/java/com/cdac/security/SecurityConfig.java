package com.cdac.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

// Central Spring Security configuration for both Thymeleaf MVC and REST APIs
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtAuthFilter jwtAuthFilter;
	private final CustomUserDetailsService userDetailsService;

	// BCrypt hashes passwords securely with salt before saving to MySQL
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Spring Security 7 constructor takes UserDetailsService directly
	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder());
		return provider;
	}

	// Exposes AuthenticationManager for AuthController and AuthRestController
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				// Stateless JWT auth (no HTTP session)
				.csrf(AbstractHttpConfigurer::disable)
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				// Disable built-in login/logout pages so our AuthController handles /login and /logout
				.formLogin(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				.authorizeHttpRequests(auth -> auth
						// Public routes
						.requestMatchers("/", "/login", "/signup", "/logout", "/api/auth/login", "/css/**", "/error").permitAll()
						// Admin-only routes (Thymeleaf + REST)
						.requestMatchers(
								"/dashboard",
								"/admin/**",
								"/assets/add",
								"/assets/edit/**",
								"/assets/delete/**",
								"/users/**",
								"/api/users/**",
								"/repairs/**",
								"/assignments/offboard/**",
								"/assignments/history",
								"/assignments/return/**").hasRole("ADMIN")
						// Minimal REST API for Assets: Admin modifies, User/Admin reads
						.requestMatchers(HttpMethod.GET, "/api/assets/**").hasAnyRole("USER", "ADMIN")
						.requestMatchers(HttpMethod.POST, "/api/assets/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/assets/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/api/assets/**").hasRole("ADMIN")
						// All other routes (e.g. /user/assets, /assignments/my-assets, /assignments/claim/**)
						.anyRequest().authenticated())
				.exceptionHandling(ex -> ex
						.authenticationEntryPoint((request, response, authException) -> {
							if (request.getRequestURI().startsWith("/api/")) {
								response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
								response.setContentType("application/json");
								response.getWriter().write("{\"status\":\"Failed\",\"message\":\"Unauthorized - Invalid or missing token\"}");
							} else {
								response.sendRedirect("/login");
							}
						})
						.accessDeniedHandler((request, response, accessDeniedException) -> {
							if (request.getRequestURI().startsWith("/api/")) {
								response.setStatus(HttpServletResponse.SC_FORBIDDEN);
								response.setContentType("application/json");
								response.getWriter().write("{\"status\":\"Failed\",\"message\":\"Forbidden - Admin role required\"}");
							} else {
								response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
							}
						}))
				.authenticationProvider(authenticationProvider())
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

}
