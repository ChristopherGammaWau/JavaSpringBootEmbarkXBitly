package com.embarkX.urlShortner.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.embarkX.urlShortner.dtos.LoginRequest;
import com.embarkX.urlShortner.models.User;
import com.embarkX.urlShortner.repository.UserRepository;
import com.embarkX.urlShortner.security.jwt.JwtAuthenticationResponse;
import com.embarkX.urlShortner.security.jwt.JwtUtils;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService {
	
	private PasswordEncoder passwordEncoder;
	private UserRepository userRepository;
	private AuthenticationManager authenticationManager;
	private JwtUtils jwtUtils;
	
	public User registerUser(User user) {
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		return userRepository.save(user);
	}
	
	public JwtAuthenticationResponse loginUser(LoginRequest loginRequest) {
		// Auth user
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequest.getUsername(),
						loginRequest.getPassword())
				);
		// TODO: Handle case 
		// Sets user as logged in for current session/request
		SecurityContextHolder.getContext().setAuthentication(authentication);
		// Generates token for the following requests
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal(); // Returns UserDetails, converts to custom implementation
		String jwt = jwtUtils.generateToken(userDetails);
		return new JwtAuthenticationResponse(jwt);
	}
	
	public User findByUsername(String username) {
		
		return userRepository.findByUsername(username).orElseThrow(
				() -> new UsernameNotFoundException("Username not found with name: " + username)
				);
		
	}
}
