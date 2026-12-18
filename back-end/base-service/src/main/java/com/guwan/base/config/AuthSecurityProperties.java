package com.guwan.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 登录/注册安全策略配置，对应 puzhi.auth.*。
 */
@Data
@ConfigurationProperties(prefix = "puzhi.auth")
public class AuthSecurityProperties {

	/** 连续登录失败达到该次数后锁定账号 */
	private int loginFailMax = 5;

	/** 账号锁定时长（分钟） */
	private long loginLockMinutes = 15;

	/** 登录用户资料缓存时长（分钟） */
	private long userCacheMinutes = 30;

	/** 注册验证码有效期（秒） */
	private long smsCodeTtlSeconds = 300;

	/** 是否开启注册验证码校验（占位阶段默认关闭） */
	private boolean captcha = false;

	/** 是否启用 Token 会话校验，实现登出即时失效 */
	private boolean tokenSession = true;

	/** 同一手机号两次短信发送的最小间隔（秒），防短信轰炸 */
	private long smsSendCooldownSeconds = 60;

	/** 同一 IP 每分钟最多发送的短信条数，防批量刷接口 */
	private long smsIpLimitPerMinute = 10;

	/** 验证码连续输错达到该次数后临时锁定 */
	private int verifyMaxAttempts = 5;

	/** 验证码输错锁定时长（分钟） */
	private long verifyLockMinutes = 15;
}
