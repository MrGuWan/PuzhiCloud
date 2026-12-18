package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 报价表
 */
@Data
@TableName("inquiry_quote")
public class InquiryQuote {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 询价ID */
    private Long inquiryId;

    /** 供应方ID */
    private Long supplierId;

    /** 报价单价 */
    private BigDecimal quotePrice;

    /** 交货周期（天） */
    private Integer deliveryDays;

    /** 状态：1有效 2被采纳 3失效 */
    private Integer status;

    /** 报价时间 */
    private LocalDateTime createTime;
}
