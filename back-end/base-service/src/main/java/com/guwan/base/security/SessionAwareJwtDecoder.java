package com.guwan.base.security;

import com.guwan.base.config.AuthSecurityProperties;
import com.guwan.base.service.AuthRedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

/**
 * JwtDecoder 装饰器：在签名/过期校验通过后，额外校验 Redis 中的会话有效性。
 *
 * <p>场景：JWT 本身无状态，登出后若不作废仍可继续使用。这里在签发时把 jti 登记到 Redis，
 * 登出时删除，解码时若会话不存在则拒绝，实现"登出即时失效 / 强制下线"。
 *
 * <p>降级：Redis 不可用时 AuthRedisService 返回放行，鉴权行为与未启用前一致。
 */
@RequiredArgsConstructor
public class SessionAwareJwtDecoder implements JwtDecoder {

	private final JwtDecoder delegate;
	private final AuthRedisService authRedisService;
	private final AuthSecurityProperties properties;

	@Override
	public Jwt decode(String token) throws JwtException {
		Jwt jwt = delegate.decode(token);

		if (properties.isTokenSession() && jwt.getId() != null && !jwt.getId().isBlank()) {
			if (!authRedisService.isTokenValid(jwt.getId())) {
				throw new BadJwtException("登录会话已失效，请重新登录");
			}
		}
		return jwt;
	}
}
