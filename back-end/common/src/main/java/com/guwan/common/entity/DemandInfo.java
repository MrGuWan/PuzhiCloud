package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 需求信息表
 */
@Data
@TableName("demand_info")
public class DemandInfo {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 采购方ID */
    private Long userId;

    /** 需求品类 */
    private String productName;

    /** 需求数量 */
    private BigDecimal quantity;

    /** 期望价格 */
    private BigDecimal expectedPrice;

    /** 需求区域 */
    private String region;

    /** 状态：1有效 0已匹配 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime createTime;
}
