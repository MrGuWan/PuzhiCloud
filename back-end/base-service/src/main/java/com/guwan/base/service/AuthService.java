package com.guwan.base.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.guwan.base.config.AuthSecurityProperties;
import com.guwan.base.dto.AuthDtos;
import com.guwan.base.mapper.SysRoleMapper;
import com.guwan.base.mapper.SysUserMapper;
import com.guwan.base.security.DbUserDetailsService;
import com.guwan.base.security.JwtTokenService;
import com.guwan.base.security.LoginUser;
import com.guwan.common.entity.SysRole;
import com.guwan.common.entity.SysUser;
import com.guwan.common.exception.BizException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

	private static final Set<String> ALLOWED_REGISTER =
			Set.of("FARMER", "ENTERPRISE", "BUYER", "CONSUMER", "EXPERT");

	private final SysUserMapper sysUserMapper;
	private final SysRoleMapper sysRoleMapper;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenService jwtTokenService;
	private final DbUserDetailsService dbUserDetailsService;
	private final AuthRedisService authRedisService;
	private final AuthSecurityProperties authProperties;
	private final AliyunSmsService aliyunSmsService;

	@Transactional
	public AuthDtos.UserVo register(AuthDtos.RegisterReq req) {
		String roleCode = req.getRoleCode().trim().toUpperCase();
		if (!ALLOWED_REGISTER.contains(roleCode)) {
			throw new BizException("该角色不允许自助注册");
		}

		String username = req.getUsername().trim();
		String phone = req.getPhone().trim();

		// 注册防刷：同手机号 60 秒内仅允许一次（Redis 不可用时放行）
		if (!authRedisService.allowRegister(phone)) {
			throw new BizException("操作过于频繁，请稍后再试");
		}

		// 验证码校验：由 puzhi.auth.captcha 开关控制，校验交由阿里云号码认证服务完成
		// 本地仅保留防爆破（连续输错临时锁定），不存储/比对验证码明文
		if (authProperties.isCaptcha()) {
			if (req.getCode() == null || req.getCode().isBlank()) {
				throw new BizException("请输入验证码");
			}
			if (authRedisService.isVerifyBlocked(phone)) {
				throw new BizException("验证码错误次数过多，请 " + authProperties.getVerifyLockMinutes() + " 分钟后再试");
			}
			if (!aliyunSmsService.checkVerificationCode(phone, req.getCode())) {
				authRedisService.recordVerifyFailure(phone);
				throw new BizException("验证码错误或已过期");
			}
			authRedisService.clearVerifyFailures(phone);
		}

		Long usernameCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getUsername, username));
		if (usernameCount != null && usernameCount > 0) {
			throw new BizException("用户名已存在");
		}

		Long phoneCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getPhone, phone));
		if (phoneCount != null && phoneCount > 0) {
			throw new BizException("手机号已注册");
		}

		SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
				.eq(SysRole::getRoleCode, roleCode)
				.last("limit 1"));
		if (role == null) {
			throw new BizException("角色不存在");
		}

		SysUser user = new SysUser();
		user.setUsername(username);
		user.setPhone(phone);
		user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
		user.setRealName(req.getRealName());
		user.setRoleId(role.getId());
		user.setCreditScore(new BigDecimal("100.00"));
		user.setCreditLevel("A");
		user.setStatus(1);
		user.setCreateTime(LocalDateTime.now());
		sysUserMapper.insert(user);

		// 注册后清理可能存在的旧缓存（以账号与手机号两个维度）
		authRedisService.evictUser(username);
		authRedisService.evictUser(phone);

		LoginUser loginUser = dbUserDetailsService.loadByUserId(user.getId());
		String token = jwtTokenService.createAccessToken(loginUser);
		return toVo(user, role, token);
	}

	public AuthDtos.UserVo login(AuthDtos.LoginReq req) {
		String account = req.getAccount().trim();

		// 登录失败锁定：达到阈值后临时拒绝，防止暴力破解
		if (authRedisService.isLocked(account)) {
			throw new BizException("账号已锁定，请 " + authProperties.getLoginLockMinutes() + " 分钟后再试");
		}

		LoginUser loginUser = loadLoginUser(account);

		if (!loginUser.isEnabled()) {
			throw new BizException("账号已禁用");
		}
		if (!passwordEncoder.matches(req.getPassword(), loginUser.getPassword())) {
			long failures = authRedisService.recordFailure(account);
			log.warn("账号 {} 登录失败，累计次数 {}", account, failures);
			throw new BizException("账号或密码错误");
		}

		// 登录成功：清除失败计数与锁定标记
		authRedisService.clearFailures(account);

		SysUser user = sysUserMapper.selectById(loginUser.getUserId());
		SysRole role = sysRoleMapper.selectById(loginUser.getRoleId());
		if (user == null || role == null) {
			throw new BadCredentialsException("账号或密码错误");
		}
		String token = jwtTokenService.createAccessToken(loginUser);
		return toVo(user, role, token);
	}

	/**
	 * 短信验证码登录：验证码校验交由阿里云号码认证服务，通过后按手机号签发 JWT。
	 * 防爆破复用验证码错误次数锁定；用户信息走 Redis 缓存，减轻 DB 压力。
	 */
	public AuthDtos.UserVo loginBySms(AuthDtos.SmsLoginReq req) {
		String phone = req.getPhone().trim();

		if (authRedisService.isVerifyBlocked(phone)) {
			throw new BizException("验证码错误次数过多，请 " + authProperties.getVerifyLockMinutes() + " 分钟后再试");
		}
		if (!aliyunSmsService.checkVerificationCode(phone, req.getCode())) {
			authRedisService.recordVerifyFailure(phone);
			throw new BizException("验证码错误或已过期");
		}

		LoginUser loginUser;
		try {
			loginUser = dbUserDetailsService.loadByPhone(phone);
		} catch (UsernameNotFoundException ex) {
			throw new BizException("手机号未注册，请先注册");
		}
		if (!loginUser.isEnabled()) {
			throw new BizException("账号已禁用");
		}

		authRedisService.clearVerifyFailures(phone);
		authRedisService.clearFailures(phone);

		SysUser user = sysUserMapper.selectById(loginUser.getUserId());
		SysRole role = sysRoleMapper.selectById(loginUser.getRoleId());
		if (user == null || role == null) {
			throw new BizException("账号数据异常");
		}
		String token = jwtTokenService.createAccessToken(loginUser);
		log.info("短信登录成功: userId={}, phone={}, roleCode={}",
				user.getId(), AliyunSmsService.maskPhone(phone), role.getRoleCode());
		return toVo(user, role, token);
	}

	/**
	 * 优先从 Redis 缓存读取登录用户，未命中则回源数据库并写入缓存，减轻 DB 压力。
	 */
	private LoginUser loadLoginUser(String account) {
		AuthRedisService.CachedUser cached = authRedisService.getCachedUser(account);
		if (cached != null) {
			return new LoginUser(cached.getUserId(), cached.getUsername(), cached.getPasswordHash(),
					cached.getRoleId(), cached.getRoleCode(), cached.getRoleName(), cached.isEnabled());
		}

		LoginUser loginUser;
		try {
			loginUser = dbUserDetailsService.loadByAccount(account);
		} catch (UsernameNotFoundException ex) {
			throw new BizException("账号或密码错误");
		}
		authRedisService.cacheUser(account, new AuthRedisService.CachedUser(
				loginUser.getUserId(), loginUser.getUsername(), loginUser.getPassword(),
				loginUser.getRoleId(), loginUser.getRoleCode(), loginUser.getRoleName(), loginUser.isEnabled()));
		return loginUser;
	}

	public AuthDtos.UserVo profile(Long userId) {
		SysUser user = sysUserMapper.selectById(userId);
		if (user == null) {
			throw new BizException("用户不存在");
		}
		SysRole role = sysRoleMapper.selectById(user.getRoleId());
		if (role == null) {
			throw new BizException("角色数据异常");
		}
		return toVo(user, role, null);
	}

	private AuthDtos.UserVo toVo(SysUser user, SysRole role, String token) {
		AuthDtos.UserVo vo = new AuthDtos.UserVo();
		vo.setId(user.getId());
		vo.setUsername(user.getUsername());
		vo.setPhone(user.getPhone());
		vo.setRealName(user.getRealName());
		vo.setRoleId(user.getRoleId());
		vo.setRoleCode(role.getRoleCode());
		vo.setRoleName(role.getRoleName());
		vo.setCreditLevel(user.getCreditLevel());
		vo.setStatus(user.getStatus());
		if (token != null) {
			vo.setToken(token);
			vo.setTokenType("Bearer");
			vo.setExpiresIn(jwtTokenService.expireSeconds());
		}
		return vo;
	}
}
