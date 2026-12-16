package com.cdac.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cdac.entities.LoginDetails;
import com.cdac.entities.Role;

public interface LoginDetailsRepository extends JpaRepository<LoginDetails, Long> {

	// Fetch active users only (soft delete filter)
	List<LoginDetails> findByStatusTrue();

	// Used during login and Spring Security UserDetails lookup
	Optional<LoginDetails> findByEmailAndStatusTrue(String email);

	// Prevent duplicate email registration (case-insensitive)
	boolean existsByEmail(String email);

	boolean existsByEmailIgnoreCase(String email);

	// Fetch active users by role (e.g. list employees for offboarding check)
	List<LoginDetails> findByStatusTrueAndRole(Role role);

}
