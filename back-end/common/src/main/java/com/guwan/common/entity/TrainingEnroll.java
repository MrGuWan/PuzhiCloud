package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 培训报名表
 */
@Data
@TableName("training_enroll")
public class TrainingEnroll {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 报名用户ID */
    private Long userId;

    /** 报名时间 */
    private LocalDateTime enrollTime;

    /** 签到状态：0未签 1已签 */
    private Integer signStatus;
}
