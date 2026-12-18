package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 价格预测表
 */
@Data
@TableName("price_forecast")
public class PriceForecast {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类ID */
    private Long categoryId;

    /** 预测日期 */
    private LocalDate forecastDate;

    /** 预测价格 */
    private BigDecimal forecastPrice;

    /** 趋势：上涨/持平/下跌 */
    private String trend;

    /** 生成时间 */
    private LocalDateTime createTime;
}
