package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 询价表
 */
@Data
@TableName("inquiry")
public class Inquiry {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 采购商ID */
    private Long buyerId;

    /** 产品ID */
    private Long productId;

    /** 意向数量 */
    private Integer quantity;

    /** 期望价格 */
    private BigDecimal expectedPrice;

    /** 状态：0询价中 1已报价 2关闭 */
    private Integer status;

    /** 发起时间 */
    private LocalDateTime createTime;
}
