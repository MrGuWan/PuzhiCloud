package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 用户优惠券表
 */
@Data
@TableName("user_coupon")
public class UserCoupon {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 优惠券ID */
    private Long couponId;

    /** 领取时间 */
    private LocalDateTime getTime;

    /** 使用时间 */
    private LocalDateTime useTime;

    /** 状态：1未用 2已用 3过期 */
    private Integer status;
}
