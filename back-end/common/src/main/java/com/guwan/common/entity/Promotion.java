package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 营销活动表
 */
@Data
@TableName("promotion")
public class Promotion {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动名称 */
    private String activityName;

    /** 类型：1优惠券 2满减 3秒杀 */
    private Integer type;

    /** 活动规则(JSON) */
    private String ruleJson;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 状态：0未开始 1进行中 2结束 */
    private Integer status;
}
