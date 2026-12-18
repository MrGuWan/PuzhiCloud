package com.guwan.base.controller;

import com.guwan.base.config.AuthSecurityProperties;
import com.guwan.base.dto.AuthDtos;
import com.guwan.base.security.AuthContext;
import com.guwan.base.service.AliyunSmsService;
import com.guwan.base.service.AuthRedisService;
import com.guwan.base.service.AuthService;
import com.guwan.common.exception.BizException;
import com.guwan.common.result.R;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	private final AuthRedisService authRedisService;
	private final AuthSecurityProperties authProperties;
	private final AliyunSmsService aliyunSmsService;

	@PostMapping("/login")
	public R<AuthDtos.UserVo> login(@Valid @RequestBody AuthDtos.LoginReq req) {
		log.info("登录请求: account={}", req.getAccount());
		AuthDtos.UserVo vo = authService.login(req);
		log.info("登录成功: id={}, username={}, roleCode={}", vo.getId(), vo.getUsername(), vo.getRoleCode());
		return R.ok(vo);
	}

	/** 短信验证码登录：验证码由阿里云号码认证服务校验，通过后签发 JWT */
	@PostMapping("/login-sms")
	public R<AuthDtos.UserVo> loginBySms(@Valid @RequestBody AuthDtos.SmsLoginReq req) {
		log.info("短信登录请求: phone={}", AliyunSmsService.maskPhone(req.getPhone()));
		AuthDtos.UserVo vo = authService.loginBySms(req);
		log.info("短信登录成功: id={}, username={}, roleCode={}", vo.getId(), vo.getUsername(), vo.getRoleCode());
		return R.ok(vo);
	}

	@PostMapping("/register")
	public R<AuthDtos.UserVo> register(@Valid @RequestBody AuthDtos.RegisterReq req) {
		log.info("注册请求: username={}, phone={}, realName={}, roleCode={}",
				req.getUsername(), AliyunSmsService.maskPhone(req.getPhone()), req.getRealName(), req.getRoleCode());
		AuthDtos.UserVo vo = authService.register(req);
		log.info("注册成功: id={}, username={}, roleCode={}", vo.getId(), vo.getUsername(), vo.getRoleCode());
		return R.ok(vo);
	}

	/**
	 * 注册验证码：限流校验 → 调用号码认证服务发送（验证码由阿里云生成并托管）。
	 * 后端不生成、不存储验证码明文；手机号在日志中脱敏。
	 * interval 参数已在阿里云侧限制发送频率，这里再叠一层 IP/手机号限流防刷。
	 */
	@PostMapping("/sms-code")
	public R<Void> sendSmsCode(@Valid @RequestBody AuthDtos.SmsCodeReq req, HttpServletRequest request) {
		String phone = req.getPhone().trim();
		String ip = resolveClientIp(request);

		// 发送限流：手机号冷却 + IP 维度上限
		if (!authRedisService.allowSendSms(phone, ip)) {
			return R.fail("操作太频繁，请稍后再试");
		}

		aliyunSmsService.sendVerificationCode(phone);

		log.info("注册验证码发送请求已处理: phone={} ip={} captcha={} smsEnabled={}",
				AliyunSmsService.maskPhone(phone), ip, authProperties.isCaptcha(),
				aliyunSmsService.isEnabled());
		return R.ok(null);
	}

	@GetMapping("/me")
	public R<AuthDtos.UserVo> me() {
		Long userId = AuthContext.userId();
		Long activeRoleId = AuthContext.roleId();
		log.info("查询当前用户资料: userId={}, activeRoleId={}", userId, activeRoleId);
		AuthDtos.UserVo vo = authService.profile(userId, activeRoleId);
		log.info("查询当前用户资料成功: userId={}, username={}, roleCode={}", userId, vo.getUsername(), vo.getRoleCode());
		return R.ok(vo);
	}

	/** 切换当前生效角色：校验角色归属后重新签发 JWT，返回新令牌与角色列表 */
	@PostMapping("/switch-role")
	public R<AuthDtos.UserVo> switchRole(@Valid @RequestBody AuthDtos.SwitchRoleReq req) {
		Long userId = AuthContext.userId();
		log.info("切换角色请求: userId={}, roleCode={}", userId, req.getRoleCode());
		AuthDtos.UserVo vo = authService.switchRole(userId, req.getRoleCode());
		log.info("切换角色成功: userId={}, activeRoleCode={}", userId, vo.getRoleCode());
		return R.ok(vo);
	}

	@PostMapping("/logout")
	public R<Void> logout() {
		// 撤销当前 Token 会话，使其立即失效（Token 携带 jti）
		String jti = AuthContext.currentJwt().getId();
		if (jti != null && !jti.isBlank()) {
			authRedisService.revokeToken(jti);
		}
		log.info("登出成功，已撤销 Token 会话: jti={}", jti);
		return R.ok(null);
	}

	/** 获取客户端真实 IP：优先网关传递的 X-Forwarded-For 首地址 */
	private String resolveClientIp(HttpServletRequest request) {
		String forwarded = request.getHeader("X-Forwarded-For");
		if (forwarded != null && !forwarded.isBlank()) {
			return forwarded.split(",")[0].trim();
		}
		String ip = request.getRemoteAddr();
		return ip == null ? "unknown" : ip;
	}
}
