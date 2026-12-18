package com.guwan.base.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.guwan.base.config.AuthSecurityProperties;
import com.guwan.base.dto.AuthDtos;
import com.guwan.base.mapper.SysRoleMapper;
import com.guwan.base.mapper.SysUserMapper;
import com.guwan.base.mapper.SysUserRoleMapper;
import com.guwan.base.security.DbUserDetailsService;
import com.guwan.base.security.JwtTokenService;
import com.guwan.base.security.LoginUser;
import com.guwan.common.entity.SysRole;
import com.guwan.common.entity.SysUser;
import com.guwan.common.entity.SysUserRole;
import com.guwan.common.exception.BizException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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
	private final SysUserRoleMapper sysUserRoleMapper;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenService jwtTokenService;
	private final DbUserDetailsService dbUserDetailsService;
	private final AuthRedisService authRedisService;
	private final AuthSecurityProperties authProperties;
	private final AliyunSmsService aliyunSmsService;

	/**
	 * 注册：同一手机号可拥有多个角色，判重维度为（手机号 + 角色）。
	 * 手机号已存在则复用原 user_id 挂新角色，用户名/密码沿用原账号，不重复建号。
	 */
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

		// 验证码校验：由 puzhi.auth.captcha 开关控制，交由阿里云号码认证服务完成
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

		SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
				.eq(SysRole::getRoleCode, roleCode)
				.last("limit 1"));
		if (role == null) {
			throw new BizException("角色不存在");
		}

		// 按手机号查已有账号
		SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getPhone, phone)
				.last("limit 1"));

		if (user == null) {
			// 新手机号：校验用户名唯一后建号
			Long usernameCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
					.eq(SysUser::getUsername, username));
			if (usernameCount != null && usernameCount > 0) {
				throw new BizException("用户名已存在");
			}
			user = new SysUser();
			user.setUsername(username);
			user.setPhone(phone);
			user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
			user.setRealName(req.getRealName());
			user.setCreditScore(new BigDecimal("100.00"));
			user.setCreditLevel("A");
			user.setStatus(1);
			user.setCreateTime(LocalDateTime.now());
			sysUserMapper.insert(user);
		} else if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
			// 已有手机号：校验密码一致，防止他人冒用手机号挂新角色；验证码仍按手机号发送
			throw new BizException("该手机号已注册，添加角色请填写原账号密码");
		}

		// （手机号 + 角色）判重：已拥有该角色则拒绝重复挂载
		Long linkCount = sysUserRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
				.eq(SysUserRole::getUserId, user.getId())
				.eq(SysUserRole::getRoleId, role.getId()));
		if (linkCount != null && linkCount > 0) {
			throw new BizException("该账号已拥有此角色");
		}

		SysUserRole link = new SysUserRole();
		link.setUserId(user.getId());
		link.setRoleId(role.getId());
		link.setCreateTime(LocalDateTime.now());
		sysUserRoleMapper.insert(link);

		// 资料变更：以账号与手机号两个维度清理全部角色缓存
		authRedisService.evictUser(username);
		authRedisService.evictUser(phone);

		// 注册/新增角色后，默认以本次注册的角色作为生效角色
		LoginUser loginUser = withActiveRole(dbUserDetailsService.loadByUserId(user.getId()), role);
		String token = jwtTokenService.createAccessToken(loginUser);
		return toVo(user, loginUser, token);
	}

	public AuthDtos.UserVo login(AuthDtos.LoginReq req) {
		String account = req.getAccount().trim();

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

		authRedisService.clearFailures(account);

		SysUser user = sysUserMapper.selectById(loginUser.getUserId());
		if (user == null) {
			throw new BadCredentialsException("账号或密码错误");
		}
		String token = jwtTokenService.createAccessToken(loginUser);
		return toVo(user, loginUser, token);
	}

	/** 短信验证码登录：验证码由阿里云校验，通过后按手机号签发 JWT（默认第一个角色生效） */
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
		if (user == null) {
			throw new BizException("账号数据异常");
		}
		String token = jwtTokenService.createAccessToken(loginUser);
		log.info("短信登录成功: userId={}, phone={}, roleCode={}",
				user.getId(), AliyunSmsService.maskPhone(phone), loginUser.getRoleCode());
		return toVo(user, loginUser, token);
	}

	/**
	 * 切换当前生效角色：校验目标角色确为用户所有，重新签发带 activeRoleId 的 JWT。
	 * 前端切换成功后应立即用新 token 替换本地令牌。
	 */
	public AuthDtos.UserVo switchRole(Long userId, String roleCode) {
		String target = roleCode == null ? "" : roleCode.trim().toUpperCase();
		SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
				.eq(SysRole::getRoleCode, target)
				.last("limit 1"));
		if (role == null) {
			throw new BizException("角色不存在");
		}

		Long owned = sysUserRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
				.eq(SysUserRole::getUserId, userId)
				.eq(SysUserRole::getRoleId, role.getId()));
		if (owned == null || owned == 0) {
			throw new BizException("您尚未开通该角色");
		}

		SysUser user = sysUserMapper.selectById(userId);
		if (user == null) {
			throw new BizException("用户不存在");
		}
		if (user.getStatus() != null && user.getStatus() != 1) {
			throw new BizException("账号已禁用");
		}

		LoginUser loginUser = withActiveRole(dbUserDetailsService.loadByUserId(userId), role);
		String token = jwtTokenService.createAccessToken(loginUser);
		log.info("切换角色成功: userId={}, activeRole={}", userId, target);
		return toVo(user, loginUser, token);
	}

	/** 优先从角色维度缓存读取，未命中则回源数据库并写入缓存；缓存失效不影响登录 */
	private LoginUser loadLoginUser(String account) {
		// 先回源拿到该用户的默认生效角色，才能定位 (account, roleCode) 缓存 key
		LoginUser fresh;
		try {
			fresh = dbUserDetailsService.loadByAccount(account);
		} catch (UsernameNotFoundException ex) {
			throw new BizException("账号或密码错误");
		}

		AuthRedisService.CachedUser cached = authRedisService.getCachedUser(account, fresh.getRoleCode());
		if (cached != null && cached.getRoles() != null) {
			return new LoginUser(cached.getUserId(), cached.getUsername(), cached.getPasswordHash(),
					cached.getRoleId(), cached.getRoleCode(), cached.getRoleName(), cached.getRoles(), cached.isEnabled());
		}

		authRedisService.cacheUser(account, fresh.getRoleCode(), toCached(fresh));
		return fresh;
	}

	private AuthRedisService.CachedUser toCached(LoginUser user) {
		return new AuthRedisService.CachedUser(user.getUserId(), user.getUsername(), user.getPassword(),
				user.getRoleId(), user.getRoleCode(), user.getRoleName(), user.getRoles(), user.isEnabled());
	}

	/** 将登录主体的生效角色切换为指定角色，保留全部角色列表 */
	private LoginUser withActiveRole(LoginUser source, SysRole role) {
		return new LoginUser(source.getUserId(), source.getUsername(), source.getPassword(),
				role.getId(), role.getRoleCode(), role.getRoleName(), source.getRoles(), source.isEnabled());
	}

	/**
	 * 当前用户资料：按 JWT 中的 activeRoleId 还原生效角色，避免 /me 覆盖切换后的角色。
	 * activeRoleId 为空时兼容为默认第一个角色。
	 */
	public AuthDtos.UserVo profile(Long userId, Long activeRoleId) {
		SysUser user = sysUserMapper.selectById(userId);
		if (user == null) {
			throw new BizException("用户不存在");
		}
		LoginUser loginUser = dbUserDetailsService.loadByUserId(userId);
		if (activeRoleId != null) {
			AuthDtos.RoleVo active = loginUser.getRoles().stream()
					.filter(r -> activeRoleId.equals(r.getRoleId()))
					.findFirst().orElse(null);
			if (active != null) {
				loginUser = new LoginUser(loginUser.getUserId(), loginUser.getUsername(), loginUser.getPassword(),
						active.getRoleId(), active.getRoleCode(), active.getRoleName(),
						loginUser.getRoles(), loginUser.isEnabled());
			}
		}
		return toVo(user, loginUser, null);
	}

	private AuthDtos.UserVo toVo(SysUser user, LoginUser loginUser, String token) {
		AuthDtos.UserVo vo = new AuthDtos.UserVo();
		vo.setId(user.getId());
		vo.setUsername(user.getUsername());
		vo.setPhone(user.getPhone());
		vo.setRealName(user.getRealName());
		vo.setActiveRoleId(loginUser.getRoleId());
		vo.setRoleId(loginUser.getRoleId());
		vo.setRoleCode(loginUser.getRoleCode());
		vo.setRoleName(loginUser.getRoleName());
		vo.setRoles(loginUser.getRoles());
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
