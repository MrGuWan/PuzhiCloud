package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 优惠券表
 */
@Data
@TableName("coupon")
public class Coupon {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 券名称 */
    private String couponName;

    /** 优惠金额 */
    private BigDecimal discount;

    /** 使用门槛 */
    private BigDecimal threshold;

    /** 有效天数 */
    private Integer validDays;

    /** 状态 */
    private Integer status;
}
