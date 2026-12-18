package com.guwan.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 阿里云号码认证服务（短信认证）配置，对应 puzhi.sms.*。
 *
 * <p>安全约定：access-key-id / access-key-secret 不写入配置文件明文，
 * 必须通过环境变量注入（见 application.yml 中的 ${ALIYUN_SMS_ACCESS_KEY_ID:} 占位）。
 *
 * <p>与短信服务（dysmsapi）不同：号码认证服务的验证码生成与校验均由阿里云接管，
 * 后端只需调用发送与校验两个 API，本地不再生成/存储/比对验证码明文。
 */
@Data
@ConfigurationProperties(prefix = "puzhi.sms")
public class AliyunSmsProperties {

	/** 是否真正调用阿里云发送短信。占位阶段为 false：不发送、不校验，避免未配置时误扣费 */
	private boolean enabled = false;

	/** 阿里云 AccessKey ID（环境变量 ALIYUN_SMS_ACCESS_KEY_ID） */
	private String accessKeyId = "";

	/** 阿里云 AccessKey Secret（环境变量 ALIYUN_SMS_ACCESS_KEY_SECRET，严禁打印到日志） */
	private String accessKeySecret = "";

	/** 短信签名：号码认证服务控制台「系统赠送签名」 */
	private String signName = "";

	/** 模板 CODE：号码认证服务控制台「系统赠送模板」。系统赠送签名须搭配系统赠送模板 */
	private String templateCode = "";

	/** 地域 ID */
	private String regionId = "cn-hangzhou";

	/** 号码认证服务接入点 */
	private String endpoint = "dypnsapi.aliyuncs.com";

	/** 连接超时（毫秒） */
	private Integer connectTimeout = 3000;

	/** 读取超时（毫秒） */
	private Integer readTimeout = 3000;

	/** 验证码有效期（分钟），对应发送接口 validTime，默认 5 分钟 */
	private long validTime = 5;

	/** 同一手机号发送间隔（秒），对应发送接口 interval，默认 60 秒 */
	private long interval = 60;
}
