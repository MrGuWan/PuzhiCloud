package com.guwan.base.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

	@Transactional
	public AuthDtos.UserVo register(AuthDtos.RegisterReq req) {
		String roleCode = req.getRoleCode().trim().toUpperCase();
		if (!ALLOWED_REGISTER.contains(roleCode)) {
			throw new BizException("该角色不允许自助注册");
		}

		Long usernameCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getUsername, req.getUsername().trim()));
		if (usernameCount != null && usernameCount > 0) {
			throw new BizException("用户名已存在");
		}

		Long phoneCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getPhone, req.getPhone().trim()));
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
		user.setUsername(req.getUsername().trim());
		user.setPhone(req.getPhone().trim());
		user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
		user.setRealName(req.getRealName());
		user.setRoleId(role.getId());
		user.setCreditScore(new BigDecimal("100.00"));
		user.setCreditLevel("A");
		user.setStatus(1);
		user.setCreateTime(LocalDateTime.now());
		sysUserMapper.insert(user);

		LoginUser loginUser = dbUserDetailsService.loadByUserId(user.getId());
		return toVo(user, role, jwtTokenService.createAccessToken(loginUser));
	}

	public AuthDtos.UserVo login(AuthDtos.LoginReq req) {
		LoginUser loginUser;
		try {
			loginUser = dbUserDetailsService.loadByAccount(req.getAccount().trim());
		} catch (UsernameNotFoundException ex) {
			throw new BizException("账号或密码错误");
		}

		if (!loginUser.isEnabled()) {
			throw new BizException("账号已禁用");
		}
		if (!passwordEncoder.matches(req.getPassword(), loginUser.getPassword())) {
			throw new BizException("账号或密码错误");
		}

		SysUser user = sysUserMapper.selectById(loginUser.getUserId());
		SysRole role = sysRoleMapper.selectById(loginUser.getRoleId());
		if (user == null || role == null) {
			throw new BadCredentialsException("账号或密码错误");
		}
		return toVo(user, role, jwtTokenService.createAccessToken(loginUser));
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
