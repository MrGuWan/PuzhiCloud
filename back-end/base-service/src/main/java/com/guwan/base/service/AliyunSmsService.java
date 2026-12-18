package com.guwan.base.service;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.CheckSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.CheckSmsVerifyCodeResponse;
import com.aliyun.dypnsapi20170525.models.CheckSmsVerifyCodeResponseBody;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponseBody;
import com.aliyun.teaopenapi.models.Config;
import com.guwan.base.config.AliyunSmsProperties;
import com.guwan.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 阿里云号码认证服务（短信认证）适配层。
 *
 * <p>与自建验证码方案不同：验证码的生成、存储、有效期与校验全部由阿里云接管，
 * 后端只负责发送与校验两个 API，本地不落地验证码明文，也不再依赖 Redis 存验证码。
 * 这样免去了短信签名/模板的自行申请与验证码状态维护，接入成本更低。
 *
 * <p>安全设计：
 * <ul>
 *   <li>AccessKey 仅由环境变量注入，日志不打印密钥；</li>
 *   <li>日志手机号脱敏，且验证码明文从不进入日志；</li>
 *   <li>SDK 异常只记录异常类型，不记录可能含敏感信息的 message/堆栈；</li>
 *   <li>占位阶段（enabled=false）不发送、不校验，避免未配置时误扣费或误放行。</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AliyunSmsService {

	private static final String API_OK = "OK";
	private static final String VERIFY_PASS = "PASS";

	private final AliyunSmsProperties properties;

	private volatile Client client;

	/** 是否开启真实短信发送/校验 */
	public boolean isEnabled() {
		return properties.isEnabled();
	}

	/**
	 * 发送注册验证码（验证码由阿里云生成并托管）。
	 *
	 * @throws BizException 配置缺失或发送失败（占位阶段静默跳过）
	 */
	public void sendVerificationCode(String phone) {
		String masked = maskPhone(phone);

		if (!properties.isEnabled()) {
			log.info("[占位短信认证] phone={} 未真实发送（puzhi.sms.enabled=false）", masked);
			return;
		}

		ensureConfigured();
		try {
			SendSmsVerifyCodeRequest request = new SendSmsVerifyCodeRequest()
					.setPhoneNumber(phone)
					.setSignName(properties.getSignName())
					.setTemplateCode(properties.getTemplateCode())
					.setValidTime(properties.getValidTime())
					.setInterval(properties.getInterval());
			SendSmsVerifyCodeResponse response = getClient().sendSmsVerifyCode(request);
			SendSmsVerifyCodeResponseBody body = response.getBody();
			if (body == null || !API_OK.equalsIgnoreCase(body.getCode())) {
				String errCode = body == null ? "null" : body.getCode();
				String errMsg = body == null ? "空响应" : body.getMessage();
				log.error("短信验证码发送失败 phone={} errCode={} errMsg={}", masked, errCode, errMsg);
				throw new BizException("验证码发送失败，请稍后重试");
			}
			log.info("短信验证码发送成功 phone={} requestId={}", masked, body.getRequestId());
		} catch (BizException e) {
			throw e;
		} catch (Exception e) {
			// SDK 异常信息可能包含手机号明文，仅记录异常类型
			log.error("号码认证服务调用异常(发送) phone={} type={}", masked, e.getClass().getSimpleName());
			throw new BizException("验证码发送失败，请稍后重试");
		}
	}

	/**
	 * 校验用户输入的验证码（交由阿里云校验）。
	 *
	 * @return true 表示校验通过（阿里云返回 PASS）
	 */
	public boolean checkVerificationCode(String phone, String code) {
		String masked = maskPhone(phone);

		// 占位阶段：服务未启用时不做校验；调用方 captcha 开关关闭时本方法不会被调用
		if (!properties.isEnabled()) {
			log.info("[占位短信认证] phone={} 跳过校验（puzhi.sms.enabled=false）", masked);
			return false;
		}
		if (code == null || code.isBlank()) {
			return false;
		}

		ensureConfigured();
		try {
			CheckSmsVerifyCodeRequest request = new CheckSmsVerifyCodeRequest()
					.setPhoneNumber(phone)
					.setVerifyCode(code);
			CheckSmsVerifyCodeResponse response = getClient().checkSmsVerifyCode(request);
			CheckSmsVerifyCodeResponseBody body = response.getBody();
			if (body == null || !API_OK.equalsIgnoreCase(body.getCode())) {
				log.warn("短信验证码校验接口失败 phone={} errCode={} errMsg={}", masked,
						body == null ? "null" : body.getCode(), body == null ? "空响应" : body.getMessage());
				return false;
			}
			CheckSmsVerifyCodeResponseBody.CheckSmsVerifyCodeResponseBodyModel model = body.getModel();
			boolean pass = model != null && VERIFY_PASS.equalsIgnoreCase(model.getVerifyResult());
			log.info("短信验证码校验结果 phone={} pass={}", masked, pass);
			return pass;
		} catch (Exception e) {
			log.error("号码认证服务调用异常(校验) phone={} type={}", masked, e.getClass().getSimpleName());
			return false;
		}
	}

	/** 校验真实发送所需配置是否完整 */
	private void ensureConfigured() {
		if (isBlank(properties.getAccessKeyId()) || isBlank(properties.getAccessKeySecret())) {
			throw new BizException("短信认证服务凭证未配置，请联系管理员");
		}
		if (isBlank(properties.getSignName()) || isBlank(properties.getTemplateCode())) {
			throw new BizException("短信认证签名或模板未配置，请联系管理员");
		}
	}

	/** 懒加载 SDK Client：占位阶段凭证为空时不构造，避免启动即失败 */
	private Client getClient() throws Exception {
		Client c = client;
		if (c == null) {
			synchronized (this) {
				c = client;
				if (c == null) {
					Config config = new Config()
							.setAccessKeyId(properties.getAccessKeyId())
							.setAccessKeySecret(properties.getAccessKeySecret())
							.setRegionId(properties.getRegionId())
							.setEndpoint(properties.getEndpoint())
							.setConnectTimeout(properties.getConnectTimeout())
							.setReadTimeout(properties.getReadTimeout());
					c = new Client(config);
					client = c;
				}
			}
		}
		return c;
	}

	private static boolean isBlank(String s) {
		return s == null || s.isBlank();
	}

	/** 手机号脱敏：138****5678 */
	public static String maskPhone(String phone) {
		if (phone == null || phone.length() < 7) {
			return "***";
		}
		return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
	}
}
