package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

/**
 * 市场价格表
 */
@Data
@TableName("market_price")
public class MarketPrice {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类ID */
    private Long categoryId;

    /** 品类/规格名称 */
    private String productName;

    /** 市场价 */
    private BigDecimal price;

    /** 计价单位 */
    private String unit;

    /** 市场/产地 */
    private String market;

    /** 采集日期 */
    private LocalDate collectDate;
}
