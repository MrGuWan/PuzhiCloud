package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 产品表
 */
@Data
@TableName("product")
public class Product {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发布者ID */
    private Long userId;

    /** 分类ID */
    private Long categoryId;

    /** 产品名称 */
    private String productName;

    /** 规格 */
    private String spec;

    /** 销售单价 */
    private BigDecimal price;

    /** 产品图片地址(JSON) */
    private String images;

    /** 图文详情 */
    private String description;

    /** 状态：0下架 1上架 */
    private Integer status;

    /** 上架时间 */
    private LocalDateTime createTime;
}
