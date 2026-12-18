package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 农事任务表
 */
@Data
@TableName("farm_task")
public class FarmTask {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 农户ID */
    private Long userId;

    /** 基地ID */
    private Long baseId;

    /** 任务标题 */
    private String taskTitle;

    /** 任务类型 */
    private String taskType;

    /** 提醒日期 */
    private LocalDate remindDate;

    /** 状态：0待办 1完成 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
