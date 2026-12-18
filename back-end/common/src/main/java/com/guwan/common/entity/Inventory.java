package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 库存表
 */
@Data
@TableName("inventory")
public class Inventory {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 产品ID */
    private Long productId;

    /** 当前库存数量 */
    private Integer quantity;

    /** 库存预警线 */
    private Integer warningLine;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
