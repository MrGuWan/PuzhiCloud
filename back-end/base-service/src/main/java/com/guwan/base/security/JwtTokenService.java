package com.guwan.base.security;

import com.guwan.base.config.AuthSecurityProperties;
import com.guwan.base.config.JwtProperties;
import com.guwan.base.service.AuthRedisService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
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
	private final AuthRedisService authRedisService;
	private final AuthSecurityProperties authSecurityProperties;

	public String createAccessToken(LoginUser user) {
		Instant now = Instant.now();
		Instant expiresAt = now.plusSeconds(expireSeconds());

		String jti = UUID.randomUUID().toString();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(jwtProperties.getIssuer())
				.issuedAt(now)
				.expiresAt(expiresAt)
				// jti 作为会话唯一标识，用于 Redis 登记与登出撤销（即时失效）
				.id(jti)
				.subject(String.valueOf(user.getUserId()))
				.claim("uid", user.getUserId())
				.claim("username", user.getUsername())
				.claim("roleId", user.getRoleId())
				.claim("roleCode", user.getRoleCode())
				.claim("roles", List.of(user.getRoleCode()))
				.build();

		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

		// 签发即登记会话：登出时撤销该 jti 即可让 Token 立即失效
		if (authSecurityProperties.isTokenSession()) {
			authRedisService.saveToken(jti, user.getUserId(), expireSeconds());
		}
		return token;
	}

	public long expireSeconds() {
		return jwtProperties.getExpireMinutes() * 60;
	}
}
