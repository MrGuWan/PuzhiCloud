package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 采收批次表
 */
@Data
@TableName("harvest_batch")
public class HarvestBatch {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 批次编号 */
    private String batchNo;

    /** 基地ID */
    private Long baseId;

    /** 采收日期 */
    private LocalDate harvestDate;

    /** 采收产量（kg） */
    private BigDecimal quantity;

    /** 质量等级 */
    private String qualityGrade;

    /** 创建时间 */
    private LocalDateTime createTime;
}
