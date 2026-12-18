package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import lombok.Data;

/**
 * 质量抽检表
 */
@Data
@TableName("quality_check")
public class QualityCheck {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 被抽检批次ID */
    private Long batchId;

    /** 抽检人ID */
    private Long checkerId;

    /** 抽检日期 */
    private LocalDate checkDate;

    /** 结果：1合格 2不合格 */
    private Integer result;

    /** 抽检报告说明 */
    private String report;

    /** 状态：1已处理 0待处理 */
    private Integer status;
}
