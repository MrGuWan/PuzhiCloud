package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 评价表
 */
@Data
@TableName("review")
public class Review {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 评价用户ID */
    private Long userId;

    /** 订单ID */
    private Long orderId;

    /** 产品ID */
    private Long productId;

    /** 评分1-5星 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 晒单图片(JSON) */
    private String images;

    /** 状态：0待审 1显示 2隐藏 */
    private Integer status;

    /** 评价时间 */
    private LocalDateTime createTime;
}
