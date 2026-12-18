package com.guwan.base.controller;

import com.guwan.base.dto.AuthDtos;
import com.guwan.base.security.AuthContext;
import com.guwan.base.service.AuthService;
import com.guwan.common.result.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/register")
	public R<AuthDtos.UserVo> register(@Valid @RequestBody AuthDtos.RegisterReq req) {
		return R.ok(authService.register(req));
	}

	@PostMapping("/login")
	public R<AuthDtos.UserVo> login(@Valid @RequestBody AuthDtos.LoginReq req) {
		return R.ok(authService.login(req));
	}

	@GetMapping("/me")
	public R<AuthDtos.UserVo> me() {
		return R.ok(authService.profile(AuthContext.userId()));
	}

	/**
	 * JWT 无状态，登出由客户端丢弃 Token 即可；预留服务端扩展点。
	 */
	@PostMapping("/logout")
	public R<Void> logout() {
		return R.ok(null);
	}
}
