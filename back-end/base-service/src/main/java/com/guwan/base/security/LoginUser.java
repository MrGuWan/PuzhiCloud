package com.guwan.base.security;

import com.guwan.base.dto.AuthDtos;
import java.util.Collection;
import java.util.List;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
public class LoginUser implements UserDetails {

	private final Long userId;
	private final String username;
	private final String password;
	/** 当前生效角色ID（可经 switch-role 切换，写入 JWT activeRoleId） */
	private final Long roleId;
	private final String roleCode;
	private final String roleName;
	/** 该用户拥有的全部角色（用于登录返回与角色切换） */
	private final List<AuthDtos.RoleVo> roles;
	private final boolean enabled;
	private final Collection<? extends GrantedAuthority> authorities;

	public LoginUser(Long userId, String username, String password, Long roleId, String roleCode,
			String roleName, boolean enabled) {
		this(userId, username, password, roleId, roleCode, roleName,
				List.of(new AuthDtos.RoleVo(roleId, roleCode, roleName)), enabled);
	}

	public LoginUser(Long userId, String username, String password, Long roleId, String roleCode,
			String roleName, List<AuthDtos.RoleVo> roles, boolean enabled) {
		this.userId = userId;
		this.username = username;
		this.password = password;
		this.roleId = roleId;
		this.roleCode = roleCode;
		this.roleName = roleName;
		this.roles = roles == null || roles.isEmpty()
				? List.of(new AuthDtos.RoleVo(roleId, roleCode, roleName)) : List.copyOf(roles);
		this.enabled = enabled;
		this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + roleCode));
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return enabled;
	}
}
