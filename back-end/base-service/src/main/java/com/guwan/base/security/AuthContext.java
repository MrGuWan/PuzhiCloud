package com.guwan.base.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class AuthContext {

	private AuthContext() {
	}

	public static Long userId() {
		Jwt jwt = currentJwt();
		Object uid = jwt.getClaim("uid");
		if (uid instanceof Number number) {
			return number.longValue();
		}
		return Long.valueOf(jwt.getSubject());
	}

	public static String username() {
		Jwt jwt = currentJwt();
		String username = jwt.getClaimAsString("username");
		return username != null ? username : jwt.getSubject();
	}

	public static String roleCode() {
		return currentJwt().getClaimAsString("roleCode");
	}

	/** 当前生效角色ID：优先读 activeRoleId，兼容旧令牌的 roleId */
	public static Long roleId() {
		Jwt jwt = currentJwt();
		Object roleId = jwt.getClaim("activeRoleId");
		if (roleId == null) {
			roleId = jwt.getClaim("roleId");
		}
		if (roleId instanceof Number number) {
			return number.longValue();
		}
		return roleId == null ? null : Long.valueOf(roleId.toString());
	}

	public static Jwt currentJwt() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication instanceof JwtAuthenticationToken token) {
			return token.getToken();
		}
		throw new IllegalStateException("当前请求未认证");
	}
}
