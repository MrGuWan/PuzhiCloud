package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 培训课程表
 */
@Data
@TableName("training_course")
public class TrainingCourse {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程名称 */
    private String title;

    /** 授课教师 */
    private String teacher;

    /** 形式：1线上 2线下 */
    private Integer courseType;

    /** 开课时间 */
    private LocalDateTime startTime;

    /** 上课地点 */
    private String location;

    /** 招生名额 */
    private Integer quota;

    /** 状态：1报名中 0截止 */
    private Integer status;
}
