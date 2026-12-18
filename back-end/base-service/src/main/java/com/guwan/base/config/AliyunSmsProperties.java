package com.guwan.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 阿里云短信服务配置，对应 puzhi.sms.*。
 *
 * <p>安全约定：access-key-id / access-key-secret 不写入配置文件明文，
 * 必须通过环境变量注入（见 application.yml 中的 ${ALIYUN_SMS_ACCESS_KEY_ID:} 占位）。
 */
@Data
@ConfigurationProperties(prefix = "puzhi.sms")
public class AliyunSmsProperties {

	/** 是否真正调用阿里云发送短信。占位阶段为 false：仅生成验证码写日志，不产生真实扣费短信。 */
	private boolean enabled = false;

	/** 阿里云 AccessKey ID（环境变量 ALIYUN_SMS_ACCESS_KEY_ID） */
	private String accessKeyId = "";

	/** 阿里云 AccessKey Secret（环境变量 ALIYUN_SMS_ACCESS_KEY_SECRET，严禁打印到日志） */
	private String accessKeySecret = "";

	/** 短信签名，如「埔芝云」 */
	private String signName = "";

	/** 短信模板 CODE，如 SMS_123456789 */
	private String templateCode = "";

	/** 地域 ID */
	private String regionId = "cn-hangzhou";

	/** 短信服务接入点 */
	private String endpoint = "dysmsapi.aliyuncs.com";

	/** 连接超时（毫秒） */
	private Integer connectTimeout = 3000;

	/** 读取超时（毫秒） */
	private Integer readTimeout = 3000;

	/** 验证码模板变量名称，默认 code（模板内容形如：您的验证码为 ${code}） */
	private String templateParamName = "code";

	/** 是否允许验证码明文写入日志（仅占位联调可开启，生产必须关闭） */
	private boolean devCodeLog = false;
}
