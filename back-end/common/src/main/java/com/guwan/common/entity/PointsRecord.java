package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 积分明细表
 */
@Data
@TableName("points_record")
public class PointsRecord {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 类型：1获取 2兑换 3抵扣 */
    private Integer changeType;

    /** 变动积分 */
    private Integer points;

    /** 说明 */
    private String description;

    /** 发生时间 */
    private LocalDateTime createTime;
}
