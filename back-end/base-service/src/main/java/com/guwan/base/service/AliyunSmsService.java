package com.guwan.base.service;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.dysmsapi20170525.models.SendSmsResponseBody;
import com.aliyun.teaopenapi.models.Config;
import com.guwan.base.config.AliyunSmsProperties;
import com.guwan.common.exception.BizException;
import java.security.SecureRandom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 阿里云短信服务：注册验证码发送。
 *
 * <p>安全设计：
 * <ul>
 *   <li>AccessKey 仅从环境变量注入，配置文件与日志均不出现明文密钥；</li>
 *   <li>验证码由 {@link SecureRandom} 生成，避免可预测的 Math.random；</li>
 *   <li>日志中手机号脱敏、验证码与密钥不落日志（dev-code-log 仅占位联调可临时开启）；</li>
 *   <li>启用真实发送时校验凭证完整性，缺失即明确失败，不做静默降级「假成功」。</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AliyunSmsService {

	private static final SecureRandom RANDOM = new SecureRandom();

	private final AliyunSmsProperties properties;

	private volatile Client client;

	/** 是否开启真实短信发送 */
	public boolean isEnabled() {
		return properties.isEnabled();
	}

	/** 密码学安全的 6 位数字验证码 */
	public String generateCode() {
		return String.format("%06d", RANDOM.nextInt(1_000_000));
	}

	/**
	 * 发送注册验证码。
	 *
	 * @throws BizException 配置缺失或发送失败（占位阶段不抛异常）
	 */
	public void sendVerificationCode(String phone, String code) {
		String masked = maskPhone(phone);

		// 占位阶段：不调用阿里云、不产生扣费短信；按开关决定是否把验证码写入日志
		if (!properties.isEnabled()) {
			if (properties.isDevCodeLog()) {
				log.warn("[占位短信] phone={} code={}（未真实发送，生产环境务必关闭 dev-code-log）", masked, code);
			} else {
				log.info("[占位短信] phone={} 验证码已生成，未真实发送（puzhi.sms.enabled=false）", masked);
			}
			return;
		}

		ensureConfigured();
		try {
			SendSmsRequest request = new SendSmsRequest()
					.setPhoneNumbers(phone)
					.setSignName(properties.getSignName())
					.setTemplateCode(properties.getTemplateCode())
					.setTemplateParam(buildTemplateParam(code));
			SendSmsResponse response = getClient().sendSms(request);
			SendSmsResponseBody body = response.getBody();
			if (body == null || !"OK".equalsIgnoreCase(body.getCode())) {
				String errCode = body == null ? "null" : body.getCode();
				String errMsg = body == null ? "空响应" : body.getMessage();
				log.error("短信发送失败 phone={} errCode={} errMsg={} requestId={}",
						masked, errCode, errMsg, body == null ? "" : body.getRequestId());
				throw new BizException("验证码发送失败，请稍后重试");
			}
			log.info("短信发送成功 phone={} bizId={} requestId={}", masked, body.getBizId(), body.getRequestId());
		} catch (BizException e) {
			throw e;
		} catch (Exception e) {
			// SDK 异常信息可能包含手机号明文与验证码，仅记录异常类型，不记录 message/堆栈
			log.error("短信服务调用异常 phone={} type={}", masked, e.getClass().getSimpleName());
			throw new BizException("验证码发送失败，请稍后重试");
		}
	}

	/** 校验真实发送所需配置是否完整 */
	private void ensureConfigured() {
		if (isBlank(properties.getAccessKeyId()) || isBlank(properties.getAccessKeySecret())) {
			throw new BizException("短信服务凭证未配置，请联系管理员");
		}
		if (isBlank(properties.getSignName()) || isBlank(properties.getTemplateCode())) {
			throw new BizException("短信签名或模板未配置，请联系管理员");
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

	private String buildTemplateParam(String code) {
		return "{\"" + properties.getTemplateParamName() + "\":\"" + code + "\"}";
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
