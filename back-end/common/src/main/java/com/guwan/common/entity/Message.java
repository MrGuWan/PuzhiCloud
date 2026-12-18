package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 消息表
 */
@Data
@TableName("message")
public class Message {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 接收用户ID */
    private Long userId;

    /** 消息标题 */
    private String title;

    /** 消息内容 */
    private String content;

    /** 类型：1订单 2审核 3提醒 4系统 */
    private Integer msgType;

    /** 是否已读：0否 1是 */
    private Integer isRead;

    /** 发送时间 */
    private LocalDateTime createTime;
}
