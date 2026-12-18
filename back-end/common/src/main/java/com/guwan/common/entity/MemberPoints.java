package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 会员积分表
 */
@Data
@TableName("member_points")
public class MemberPoints {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 当前积分 */
    private Integer totalPoints;

    /** 会员等级 */
    private String level;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
