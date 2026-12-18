package com.guwan.base.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.guwan.base.dto.AuthDtos;
import com.guwan.base.mapper.SysRoleMapper;
import com.guwan.base.mapper.SysUserMapper;
import com.guwan.base.mapper.SysUserRoleMapper;
import com.guwan.common.entity.SysRole;
import com.guwan.common.entity.SysUser;
import com.guwan.common.entity.SysUserRole;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DbUserDetailsService implements UserDetailsService {

	private final SysUserMapper sysUserMapper;
	private final SysRoleMapper sysRoleMapper;
	private final SysUserRoleMapper sysUserRoleMapper;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getUsername, username)
				.last("limit 1"));
		if (user == null) {
			throw new UsernameNotFoundException("用户不存在");
		}
		return toLoginUser(user);
	}

	public LoginUser loadByAccount(String account) {
		SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getUsername, account)
				.last("limit 1"));
		if (user == null) {
			user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
					.eq(SysUser::getPhone, account)
					.last("limit 1"));
		}
		if (user == null) {
			throw new UsernameNotFoundException("账号或密码错误");
		}
		return toLoginUser(user);
	}

	/** 按手机号精确加载登录用户（短信验证码登录用） */
	public LoginUser loadByPhone(String phone) {
		SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getPhone, phone)
				.last("limit 1"));
		if (user == null) {
			throw new UsernameNotFoundException("手机号未注册");
		}
		return toLoginUser(user);
	}

	public LoginUser loadByUserId(Long userId) {
		SysUser user = sysUserMapper.selectById(userId);
		if (user == null) {
			throw new UsernameNotFoundException("用户不存在");
		}
		return toLoginUser(user);
	}

	/**
	 * 组装登录主体：从 sys_user_role 关联表查出该用户全部角色，
	 * 取第一个作为默认生效角色（activeRole），后续可由 switch-role 切换。
	 */
	private LoginUser toLoginUser(SysUser user) {
		List<AuthDtos.RoleVo> roles = rolesOf(user.getId());
		if (roles.isEmpty()) {
			throw new UsernameNotFoundException("用户未分配角色");
		}
		AuthDtos.RoleVo active = roles.get(0);
		boolean enabled = user.getStatus() == null || user.getStatus() == 1;
		return new LoginUser(
				user.getId(),
				user.getUsername(),
				user.getPasswordHash(),
				active.getRoleId(),
				active.getRoleCode(),
				active.getRoleName(),
				roles,
				enabled);
	}

	/** 查询用户拥有的全部角色（按角色ID升序，第一个为默认角色） */
	public List<AuthDtos.RoleVo> rolesOf(Long userId) {
		List<SysUserRole> links = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
				.eq(SysUserRole::getUserId, userId)
				.orderByAsc(SysUserRole::getRoleId));
		return links.stream()
				.map(link -> sysRoleMapper.selectById(link.getRoleId()))
				.filter(Objects::nonNull)
				.map(role -> new AuthDtos.RoleVo(role.getId(), role.getRoleCode(), role.getRoleName()))
				.toList();
	}
}
