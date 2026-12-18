package com.guwan.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "puzhi.jwt")
public class JwtProperties {

	/**
	 * HS256 密钥，长度建议至少 32 字节。
	 */
	private String secret = "puzhi-cloud-jwt-secret-change-me-32bytes-min";

	/**
	 * 签发方标识。
	 */
	private String issuer = "puzhi-cloud";

	/**
	 * Access Token 过期时间（分钟）。
	 */
	private long expireMinutes = 120;
}
