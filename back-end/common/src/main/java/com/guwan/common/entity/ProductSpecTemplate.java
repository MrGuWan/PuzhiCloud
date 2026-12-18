package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 规格模板表
 */
@Data
@TableName("product_spec_template")
public class ProductSpecTemplate {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类ID */
    private Long categoryId;

    /** 规格名称 */
    private String specName;

    /** 规格可选值 */
    private String specValue;

    /** 创建时间 */
    private LocalDateTime createTime;
}
