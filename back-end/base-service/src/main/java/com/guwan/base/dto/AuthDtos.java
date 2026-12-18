package com.guwan.base.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import lombok.Data;

public final class AuthDtos {

	private AuthDtos() {
	}

	@Data
	public static class RegisterReq {
		@NotBlank(message = "用户名不能为空")
		private String username;

		@NotBlank(message = "手机号不能为空")
		@Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
		private String phone;

		@NotBlank(message = "密码不能为空")
		private String password;

		private String realName;

		/** FARMER / ENTERPRISE / BUYER / CONSUMER / EXPERT */
		@NotBlank(message = "角色不能为空")
		private String roleCode;

		/** 注册验证码，puzhi.auth.captcha 开启时必填 */
		private String code;
	}

	@Data
	public static class LoginReq {
		@NotBlank(message = "账号不能为空")
		private String account;

		@NotBlank(message = "密码不能为空")
		private String password;
	}

	@Data
	public static class SmsCodeReq {
		@NotBlank(message = "手机号不能为空")
		@Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
		private String phone;
	}

	/** 短信验证码登录请求 */
	@Data
	public static class SmsLoginReq {
		@NotBlank(message = "手机号不能为空")
		@Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
		private String phone;

		@NotBlank(message = "请输入验证码")
		private String code;
	}

	/** 切换当前生效角色请求：roleCode 必须是该用户已拥有的角色 */
	@Data
	public static class SwitchRoleReq {
		@NotBlank(message = "角色不能为空")
		private String roleCode;
	}

	/** 角色视图（一个用户可拥有多个角色） */
	@Data
	public static class RoleVo {
		private Long roleId;
		private String roleCode;
		private String roleName;

		public RoleVo() {
		}

		public RoleVo(Long roleId, String roleCode, String roleName) {
			this.roleId = roleId;
			this.roleCode = roleCode;
			this.roleName = roleName;
		}
	}

	@Data
	public static class UserVo {
		private Long id;
		private String username;
		private String phone;
		private String realName;
		/** 当前生效角色ID（= JWT activeRoleId） */
		private Long activeRoleId;
		/** 兼容字段：当前生效角色ID */
		private Long roleId;
		private String roleCode;
		private String roleName;
		/** 该用户拥有的全部角色 */
		private List<RoleVo> roles;
		private String creditLevel;
		private Integer status;
		private String token;
		private String tokenType;
		private Long expiresIn;
	}
}
