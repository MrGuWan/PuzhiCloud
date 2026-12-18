package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 订单明细表
 */
@Data
@TableName("order_item")
public class OrderItem {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 产品ID */
    private Long productId;

    /** 购买数量 */
    private Integer quantity;

    /** 成交单价 */
    private BigDecimal unitPrice;

    /** 小计金额 */
    private BigDecimal subtotal;
}
