package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 投诉表
 */
@Data
@TableName("complaint")
public class Complaint {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 投诉人ID */
    private Long userId;

    /** 对象类型：1商品 2订单 3用户 */
    private Integer targetType;

    /** 被投诉对象ID */
    private Long targetId;

    /** 投诉内容 */
    private String content;

    /** 状态：0待处理 1处理中 2已办结 */
    private Integer status;

    /** 投诉时间 */
    private LocalDateTime createTime;
}
