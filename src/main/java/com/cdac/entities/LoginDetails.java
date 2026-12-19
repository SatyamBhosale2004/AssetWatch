package com.cdac.entities;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "login_details")
// Renames inherited BaseEntity 'id' column to 'user_id' in login_details table
@AttributeOverride(name = "id", column = @Column(name = "user_id"))
@NoArgsConstructor // Required by JPA
@Getter
@Setter
@ToString(exclude = "password") // Never print password in logs
public class LoginDetails extends BaseEntity {

	@NotBlank(message = "First name is required")
	@Size(min = 2, max = 50, message = "First name must be 2 to 50 characters")
	@Column(name = "first_name", nullable = false, length = 50)
	private String firstName;

	@NotBlank(message = "Last name is required")
	@Size(min = 2, max = 50, message = "Last name must be 2 to 50 characters")
	@Column(name = "last_name", nullable = false, length = 50)
	private String lastName;

	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
	@Column(nullable = false, unique = true, length = 100)
	private String email;

	@NotBlank(message = "Password is required")
	@Size(min = 6, message = "Password must be at least 6 characters")
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // Accept on input, never expose in JSON response
	@Column(nullable = false)
	private String password;

	@Enumerated(EnumType.STRING) // Store enum name (ROLE_ADMIN / ROLE_USER) instead of ordinal number
	@Column(nullable = false, length = 20)
	private Role role = Role.ROLE_USER;

	@NotNull(message = "Please select a department")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Department department;

	// Soft delete flag: true = active user, false = deactivated
	private boolean status = true;

}
