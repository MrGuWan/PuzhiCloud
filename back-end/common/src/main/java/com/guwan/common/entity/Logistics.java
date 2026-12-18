package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 物流表
 */
@Data
@TableName("logistics")
public class Logistics {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 物流公司 */
    private String company;

    /** 运单号 */
    private String trackingNo;

    /** 物流状态 */
    private String status;

    /** 发货时间 */
    private LocalDateTime shipTime;

    /** 签收时间 */
    private LocalDateTime arriveTime;
}
