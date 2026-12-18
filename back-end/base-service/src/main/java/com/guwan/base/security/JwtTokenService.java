package com.guwan.base.security;

import com.guwan.base.config.JwtProperties;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtTokenService {

	private final JwtEncoder jwtEncoder;
	private final JwtProperties jwtProperties;

	public String createAccessToken(LoginUser user) {
		Instant now = Instant.now();
		Instant expiresAt = now.plusSeconds(jwtProperties.getExpireMinutes() * 60);

		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(jwtProperties.getIssuer())
				.issuedAt(now)
				.expiresAt(expiresAt)
				.subject(String.valueOf(user.getUserId()))
				.claim("uid", user.getUserId())
				.claim("username", user.getUsername())
				.claim("roleId", user.getRoleId())
				.claim("roleCode", user.getRoleCode())
				.claim("roles", List.of(user.getRoleCode()))
				.build();

		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	public long expireSeconds() {
		return jwtProperties.getExpireMinutes() * 60;
	}
}
