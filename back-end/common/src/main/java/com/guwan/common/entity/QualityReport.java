package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 质检报告表
 */
@Data
@TableName("quality_report")
public class QualityReport {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 产品ID */
    private Long productId;

    /** 批次编号 */
    private String batchNo;

    /** 检测报告编号 */
    private String reportNo;

    /** 多糖含量（%） */
    private BigDecimal polysaccharide;

    /** 三萜含量（%） */
    private BigDecimal triterpene;

    /** 结果：1合格 2不合格 */
    private Integer result;

    /** 报告文件地址 */
    private String reportFile;

    /** 出具时间 */
    private LocalDateTime createTime;
}
