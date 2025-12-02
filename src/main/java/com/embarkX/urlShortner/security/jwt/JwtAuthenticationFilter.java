// Filters each request and validates valid JWT token, setting app and Spring Security context accordingly
package com.embarkX.urlShortner.security.jwt;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.embarkX.urlShortner.service.UserDetailsImpl;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter extends OncePerRequestFilter{
	
	@Autowired
	private JwtUtils jwtTokenProvider;
	
	@Autowired
	// Interface implementation to load user data
	private UserDetailsService userDetailsService;
	

	// Function to authenticate the requests
	@Override
	protected void doFilterInternal(HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		try {
			// Get JWT from header
			String jwt = jwtTokenProvider.getJwtFromHeader(request);
			
			if (jwt != null && jwtTokenProvider.validateToken(jwt)) {
				String username = jwtTokenProvider.getUserNameFromJwtToken(jwt);
				UserDetails userDetails = userDetailsService.loadUserByUsername(username);
				if (userDetails != null) {
					// Usual format is "UsernamePasswordAuthenticationToken(username, password, authorities)"
					// Maybe the value of "password" is null because it's already authenticated using JWT?
					UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
					// Since the authentication uses JWT, need to manually generate WebAuthenticationDetails instance
					// Function: A holder of selected HTTP details related to a web authentication request.
					authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					// Set security context
					SecurityContextHolder.getContext().setAuthentication(authentication);
				}
			}
			
			
			
			// Validate token
			// If valid, retrieve user details
				// Set auth context using user details
		}
		catch( Exception e ) {
			e.printStackTrace();
			
			
		}
		// Keep the filter running
		filterChain.doFilter(request, response);
	}

}
