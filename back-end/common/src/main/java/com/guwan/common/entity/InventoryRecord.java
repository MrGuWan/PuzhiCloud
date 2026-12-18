package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 出入库记录表
 */
@Data
@TableName("inventory_record")
public class InventoryRecord {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 产品ID */
    private Long productId;

    /** 类型：1入库 2出库 */
    private Integer changeType;

    /** 变动数量 */
    private Integer quantity;

    /** 操作人ID */
    private Long operatorId;

    /** 操作时间 */
    private LocalDateTime createTime;
}
