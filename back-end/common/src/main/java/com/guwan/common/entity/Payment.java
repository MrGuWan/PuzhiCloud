package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 支付表
 */
@Data
@TableName("payment")
public class Payment {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 支付流水号 */
    private String payNo;

    /** 方式：1微信 2支付宝 */
    private Integer payMethod;

    /** 支付金额 */
    private BigDecimal amount;

    /** 退款金额 */
    private BigDecimal refundAmount;

    /** 状态：0待支付 1成功 2失败 3已退款 */
    private Integer status;

    /** 支付时间 */
    private LocalDateTime payTime;
}
