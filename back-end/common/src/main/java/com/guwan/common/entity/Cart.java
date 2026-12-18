package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 购物车表
 */
@Data
@TableName("cart")
public class Cart {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 买家ID */
    private Long userId;

    /** 产品ID */
    private Long productId;

    /** 数量 */
    private Integer quantity;

    /** 加入时间 */
    private LocalDateTime addTime;
}
