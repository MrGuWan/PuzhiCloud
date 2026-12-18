package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 环境监测表
 */
@Data
@TableName("env_monitor")
public class EnvMonitor {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 基地ID */
    private Long baseId;

    /** 温度（℃） */
    private BigDecimal temperature;

    /** 空气湿度（%） */
    private BigDecimal humidity;

    /** 土壤墒情（%） */
    private BigDecimal soilMoisture;

    /** 光照强度 */
    private BigDecimal lightIntensity;

    /** 告警状态：0正常 1告警 */
    private Integer warningStatus;

    /** 采集时间 */
    private LocalDateTime recordTime;
}
