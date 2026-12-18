package com.guwan.base.service;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.guwan.base.config.AuthSecurityProperties;
import com.guwan.base.dto.AuthDtos;
import java.time.Duration;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 登录/注册 Redis 增强服务。
 *
 * <p>所有 Redis 操作均带降级：连接不可用（占位阶段、服务未启动）时返回安全默认值，
 * 不阻断原有认证链路。接入真实 Redis 后增强能力自动生效。
 *
 * <p>Key 约定：
 * <ul>
 *   <li>pzc:auth:fail:{account}      登录失败计数</li>
 *   <li>pzc:auth:lock:{account}      账号锁定标记</li>
 *   <li>pzc:auth:token:{jti}         有效 Token 会话</li>
 *   <li>pzc:auth:user:{account}:{roleCode}  登录用户资料缓存（按角色维度隔离）</li>
 *   <li>pzc:auth:sms-send:{phone}    短信发送冷却（手机号维度）</li>
 *   <li>pzc:auth:sms-send:ip:{ip}    短信发送限流（IP 维度）</li>
 *   <li>pzc:auth:sms-verify:{phone}  验证码错误尝试次数</li>
 *   <li>pzc:auth:reg:phone:{phone}   注册防刷（手机号维度）</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthRedisService {

	private static final String PREFIX = "pzc:auth:";

	private final StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper;
	private final AuthSecurityProperties properties;

	// ---------- 登录失败锁定 ----------

	/** 账号是否处于锁定期 */
	public boolean isLocked(String account) {
		try {
			return Boolean.TRUE.equals(redisTemplate.hasKey(lockKey(account)));
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过登录锁定检查: {}", ex.getMessage());
			return false;
		}
	}

	/** 记录一次登录失败，返回当前失败次数；达到阈值时设置锁定标记 */
	public long recordFailure(String account) {
		try {
			String key = failKey(account);
			Long count = redisTemplate.opsForValue().increment(key);
			if (count != null && count == 1L) {
				redisTemplate.expire(key, Duration.ofMinutes(properties.getLoginLockMinutes()));
			}
			if (count != null && count >= properties.getLoginFailMax()) {
				redisTemplate.opsForValue().set(lockKey(account), "1",
						Duration.ofMinutes(properties.getLoginLockMinutes()));
				log.warn("账号 {} 连续登录失败 {} 次，已锁定 {} 分钟",
						account, count, properties.getLoginLockMinutes());
			}
			return count == null ? 0L : count;
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过登录失败计数: {}", ex.getMessage());
			return 0L;
		}
	}

	/** 登录成功后清除失败计数与锁定标记 */
	public void clearFailures(String account) {
		try {
			redisTemplate.delete(java.util.List.of(failKey(account), lockKey(account)));
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过清理登录失败计数: {}", ex.getMessage());
		}
	}

	// ---------- Token 会话（登出即时失效） ----------

	/** 签发 Token 时登记会话，有效期与 Token 一致 */
	public void saveToken(String jti, Long userId, long ttlSeconds) {
		try {
			redisTemplate.opsForValue().set(tokenKey(jti), String.valueOf(userId),
					Duration.ofSeconds(Math.max(ttlSeconds, 1)));
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过 Token 会话登记: {}", ex.getMessage());
		}
	}

	/**
	 * Token 会话是否有效。
	 * 返回 false 仅代表 Redis 明确判定该会话已被撤销；Redis 异常时放行（降级）。
	 */
	public boolean isTokenValid(String jti) {
		try {
			return Boolean.TRUE.equals(redisTemplate.hasKey(tokenKey(jti)));
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过 Token 会话校验: {}", ex.getMessage());
			return true;
		}
	}

	/** 登出时撤销 Token 会话 */
	public void revokeToken(String jti) {
		try {
			redisTemplate.delete(tokenKey(jti));
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过 Token 会话撤销: {}", ex.getMessage());
		}
	}

	// ---------- 登录用户资料缓存 ----------

	/** 读取缓存的登录用户（按角色维度）；未命中或 Redis 不可用时返回 null */
	public CachedUser getCachedUser(String account, String roleCode) {
		try {
			String json = redisTemplate.opsForValue().get(userKey(account, roleCode));
			if (json == null || json.isBlank()) {
				return null;
			}
			return objectMapper.readValue(json, CachedUser.class);
		} catch (JacksonException ex) {
			log.warn("登录用户缓存反序列化失败，将回源数据库: {}", ex.getMessage());
			return null;
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过登录用户缓存读取: {}", ex.getMessage());
			return null;
		}
	}

	/** 缓存登录用户资料（按角色维度，避免多角色互相覆盖） */
	public void cacheUser(String account, String roleCode, CachedUser user) {
		try {
			redisTemplate.opsForValue().set(userKey(account, roleCode), objectMapper.writeValueAsString(user),
					Duration.ofMinutes(properties.getUserCacheMinutes()));
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过登录用户缓存写入: {}", ex.getMessage());
		}
	}

	/** 资料变更（注册、改密、加角色）后使该账号所有角色缓存失效 */
	public void evictUser(String account) {
		try {
			java.util.Set<String> keys = redisTemplate.keys(userKeyPrefix(account));
			if (keys != null && !keys.isEmpty()) {
				redisTemplate.delete(keys);
			}
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过登录用户缓存清理: {}", ex.getMessage());
		}
	}

	// ---------- 短信发送限流（防刷 / 防轰炸）----------
	// 注：验证码的生成、存储与校验已交由阿里云号码认证服务接管，本地不再存验证码明文。

	/**
	 * 短信发送限流：手机号冷却 + IP 维度每分钟上限，双维度都通过才放行。
	 * Redis 不可用时放行（降级，不阻断占位阶段联调）。
	 */
	public boolean allowSendSms(String phone, String ip) {
		try {
			String phoneKey = PREFIX + "sms-send:" + phone;
			// setIfAbsent：冷却期内重复发送直接拒绝
			Boolean first = redisTemplate.opsForValue().setIfAbsent(phoneKey, "1",
					Duration.ofSeconds(properties.getSmsSendCooldownSeconds()));
			if (!Boolean.TRUE.equals(first)) {
				log.debug("短信发送被手机号维度冷却拦截 phone={}", phone);
				return false;
			}
			// IP 维度滑动计数（每分钟）
			String ipKey = PREFIX + "sms-send:ip:" + ip;
			Long count = redisTemplate.opsForValue().increment(ipKey);
			if (count != null && count == 1L) {
				redisTemplate.expire(ipKey, Duration.ofMinutes(1));
			}
			if (count != null && count > properties.getSmsIpLimitPerMinute()) {
				log.warn("短信发送被 IP 维度限流拦截 ip={} count={}", ip, count);
				return false;
			}
			return true;
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过短信发送限流: {}", ex.getMessage());
			return true;
		}
	}

	// ---------- 验证码错误尝试（防暴力破解）----------

	/** 验证码是否因连续输错被临时锁定 */
	public boolean isVerifyBlocked(String phone) {
		try {
			return Boolean.TRUE.equals(redisTemplate.hasKey(verifyBlockKey(phone)));
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过验证码错误锁定检查: {}", ex.getMessage());
			return false;
		}
	}

	/** 记录一次验证码错误；达到阈值则锁定一段时间，返回当前错误次数 */
	public long recordVerifyFailure(String phone) {
		try {
			String key = verifyFailKey(phone);
			Long count = redisTemplate.opsForValue().increment(key);
			if (count != null && count == 1L) {
				redisTemplate.expire(key, Duration.ofMinutes(properties.getVerifyLockMinutes()));
			}
			if (count != null && count >= properties.getVerifyMaxAttempts()) {
				redisTemplate.opsForValue().set(verifyBlockKey(phone), "1",
						Duration.ofMinutes(properties.getVerifyLockMinutes()));
				log.warn("手机号 {} 验证码连续输错 {} 次，已临时锁定", phone, count);
			}
			return count == null ? 0L : count;
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过验证码错误计数: {}", ex.getMessage());
			return 0L;
		}
	}

	/** 验证成功后清除错误计数与锁定 */
	public void clearVerifyFailures(String phone) {
		try {
			redisTemplate.delete(java.util.List.of(verifyFailKey(phone), verifyBlockKey(phone)));
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过验证码错误计数清理: {}", ex.getMessage());
		}
	}

	/** 手机号维度注册防刷：60 秒内仅允许一次 */
	public boolean allowRegister(String phone) {
		try {
			String key = PREFIX + "reg:phone:" + phone;
			Long count = redisTemplate.opsForValue().increment(key);
			if (count != null && count == 1L) {
				redisTemplate.expire(key, Duration.ofSeconds(60));
			}
			return count == null || count <= 1L;
		} catch (Exception ex) {
			log.debug("Redis 不可用，跳过注册频率限制: {}", ex.getMessage());
			return true;
		}
	}

	// ---------- Key 构造 ----------

	private String failKey(String account) { return PREFIX + "fail:" + account; }

	private String lockKey(String account) { return PREFIX + "lock:" + account; }

	private String tokenKey(String jti) { return PREFIX + "token:" + jti; }

	private String userKeyPrefix(String account) { return PREFIX + "user:" + account + ":"; }

	private String userKey(String account, String roleCode) { return userKeyPrefix(account) + roleCode; }

	private String verifyFailKey(String phone) { return PREFIX + "sms-verify:" + phone; }

	private String verifyBlockKey(String phone) { return PREFIX + "sms-verify-block:" + phone; }

	/** 登录用户缓存快照（避免直接序列化 UserDetails） */
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class CachedUser {
		private Long userId;
		private String username;
		private String passwordHash;
		private Long roleId;
		private String roleCode;
		private String roleName;
		private List<AuthDtos.RoleVo> roles;
		private boolean enabled;
	}
}
