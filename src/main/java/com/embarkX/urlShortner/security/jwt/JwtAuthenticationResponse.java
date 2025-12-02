// DTO for auth response
package com.embarkX.urlShortner.security.jwt;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtAuthenticationResponse {
	
	private String token;

}
