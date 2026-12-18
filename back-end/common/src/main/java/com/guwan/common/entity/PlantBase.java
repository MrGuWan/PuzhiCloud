package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 种植基地表
 */
@Data
@TableName("plant_base")
public class PlantBase {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属种植户ID */
    private Long userId;

    /** 基地名称 */
    private String baseName;

    /** 基地位置 */
    private String location;

    /** 种植面积（亩） */
    private BigDecimal area;

    /** 海拔（米） */
    private Integer altitude;

    /** 土壤类型 */
    private String soilType;

    /** 经度 */
    private BigDecimal longitude;

    /** 纬度 */
    private BigDecimal latitude;

    /** 创建时间 */
    private LocalDateTime createTime;
}
