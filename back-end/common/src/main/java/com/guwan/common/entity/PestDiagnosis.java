package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 病虫害诊断表
 */
@Data
@TableName("pest_diagnosis")
public class PestDiagnosis {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 农户ID */
    private Long userId;

    /** 上传的病叶/病菇图片 */
    private String imageUrl;

    /** 识别出的病虫害类型 */
    private String pestType;

    /** 防治建议 */
    private String suggestion;

    /** 识别置信度 */
    private BigDecimal confidence;

    /** 诊断时间 */
    private LocalDateTime createTime;
}
