package com.guwan.base.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.guwan.base.mapper.SysRoleMapper;
import com.guwan.base.mapper.SysUserMapper;
import com.guwan.common.entity.SysRole;
import com.guwan.common.entity.SysUser;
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

	private LoginUser toLoginUser(SysUser user) {
		SysRole role = sysRoleMapper.selectById(user.getRoleId());
		if (role == null) {
			throw new UsernameNotFoundException("角色数据异常");
		}
		boolean enabled = user.getStatus() == null || user.getStatus() == 1;
		return new LoginUser(
				user.getId(),
				user.getUsername(),
				user.getPasswordHash(),
				role.getId(),
				role.getRoleCode(),
				role.getRoleName(),
				enabled);
	}
}
