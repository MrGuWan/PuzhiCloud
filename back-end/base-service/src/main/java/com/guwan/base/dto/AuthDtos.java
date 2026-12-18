package com.guwan.base.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public final class AuthDtos {

	private AuthDtos() {
	}

	@Data
	public static class RegisterReq {
		@NotBlank(message = "用户名不能为空")
		private String username;

		@NotBlank(message = "手机号不能为空")
		private String phone;

		@NotBlank(message = "密码不能为空")
		private String password;

		private String realName;

		/** FARMER / ENTERPRISE / BUYER / CONSUMER / EXPERT */
		@NotBlank(message = "角色不能为空")
		private String roleCode;
	}

	@Data
	public static class LoginReq {
		@NotBlank(message = "账号不能为空")
		private String account;

		@NotBlank(message = "密码不能为空")
		private String password;
	}

	@Data
	public static class UserVo {
		private Long id;
		private String username;
		private String phone;
		private String realName;
		private Long roleId;
		private String roleCode;
		private String roleName;
		private String creditLevel;
		private Integer status;
		private String token;
		private String tokenType;
		private Long expiresIn;
	}
}
