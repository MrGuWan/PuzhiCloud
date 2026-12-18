package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 售后表
 */
@Data
@TableName("after_sale")
public class AfterSale {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 申请人ID */
    private Long userId;

    /** 类型：1退货 2换货 3退款 */
    private Integer type;

    /** 申请原因 */
    private String reason;

    /** 凭证图片(JSON) */
    private String evidence;

    /** 状态：0待审 1同意 2驳回 3完成 */
    private Integer status;

    /** 申请时间 */
    private LocalDateTime createTime;
}
