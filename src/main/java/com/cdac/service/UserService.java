package com.cdac.service;

import java.util.List;

import com.cdac.entities.LoginDetails;

public interface UserService {

	LoginDetails registerUser(LoginDetails user);

	LoginDetails findByEmail(String email);

	LoginDetails findById(Long userId);

	List<LoginDetails> getAllActiveUsers();

	List<LoginDetails> getAllActiveEmployees();

	String softDeleteUser(Long userId);

}
