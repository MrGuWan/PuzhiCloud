package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 供应信息表
 */
@Data
@TableName("supply_info")
public class SupplyInfo {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 供应方ID */
    private Long userId;

    /** 供应品类 */
    private String productName;

    /** 可供应数量 */
    private BigDecimal quantity;

    /** 期望单价 */
    private BigDecimal price;

    /** 所在区域 */
    private String region;

    /** 状态：1有效 0失效 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime createTime;
}
