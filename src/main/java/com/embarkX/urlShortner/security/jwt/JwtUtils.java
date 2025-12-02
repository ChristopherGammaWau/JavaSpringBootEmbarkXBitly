// Utility class for generating, parsing, and validating JWTs	
package com.embarkX.urlShortner.security.jwt;

import java.security.Key;
import java.util.Base64.Decoder;
import java.util.Date;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authorization.AuthorityAuthorizationDecision;
import org.springframework.stereotype.Component;

import com.embarkX.urlShortner.service.UserDetailsImpl;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class JwtUtils {
	
	@Value("${jwt.secret}") // Inject value using spring from application.properties file
	private String jwtSecret; // Secret string to generate key
	
	@Value("${jwt.expiration-ms}")
	private int jwtExpirationMs; // Expiration time in miliseconds
	
	// HELPER METHOD
	// Retrieve JWT token substring header
	public String getJwtFromHeader(HttpServletRequest request) {
		String bearerToken = request.getHeader("Authorization");
		if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7);
		}
		return null;
	}
	
	/**
	 * @param userDetails
	 * @return
	 */
	public String generateToken(UserDetailsImpl userDetails) {
		String username = userDetails.getUsername();
		String roles = userDetails.getAuthorities().stream()
				.map(authority -> authority.getAuthority())
				.collect(Collectors.joining(","));
		
		// 172800000 = 2 days in miliseconds
		return Jwts.builder().subject(username)
				.claim("roles", roles)
				.issuedAt(new Date())
				.expiration(new Date((new Date().getTime() + jwtExpirationMs)))
				.signWith(key())
				.compact();
	}
	
	// Retrieves username stored in "subject" from the token
	public String getUserNameFromJwtToken(String token) {
		return Jwts.parser()
				.verifyWith((SecretKey) key())
				.build().parseSignedClaims(token)
				.getPayload().getSubject();
	}
	
	// Generates key using a secret
	private Key key() {
		return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
	}
	
	public boolean validateToken(String authToken) {
		try {
			Jwts.parser().verifyWith((SecretKey) key()).build().parseSignedClaims(authToken);
			return true;
		} catch (JwtException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		} catch (IllegalArgumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}
	}

}
