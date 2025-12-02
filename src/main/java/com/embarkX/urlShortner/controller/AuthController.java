package com.embarkX.urlShortner.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.embarkX.urlShortner.dtos.LoginRequest;
import com.embarkX.urlShortner.dtos.RegisterRequest;
import com.embarkX.urlShortner.models.User;
import com.embarkX.urlShortner.service.UserService;

import lombok.AllArgsConstructor;

// Controller + Response Body (JSON)
@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor // Helps to initialize variables?
public class AuthController {
	
	private UserService userService;
	
	@PostMapping("public/login")
	public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest){
		return ResponseEntity.ok(userService.loginUser(loginRequest));
	}

	@PostMapping("/public/register")
	public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest){
		User user = new User();
		user.setUsername(registerRequest.getUsername());
		user.setPassword(registerRequest.getPassword());
		user.setEmail(registerRequest.getEmail());
		user.setRole("ROLE_USER"); //TODO: Temporary test value
		userService.registerUser(user);
		return ResponseEntity.ok("User registered successfully!");
	}

}
