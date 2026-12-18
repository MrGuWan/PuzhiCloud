package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 产品分类表
 */
@Data
@TableName("product_category")
public class ProductCategory {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类名称 */
    private String cateName;

    /** 父级分类ID */
    private Long parentId;

    /** 排序号 */
    private Integer sort;

    /** 状态：1启用 0停用 */
    private Integer status;
}
