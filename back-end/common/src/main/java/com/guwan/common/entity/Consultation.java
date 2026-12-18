package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 咨询表
 */
@Data
@TableName("consultation")
public class Consultation {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 提问用户ID */
    private Long userId;

    /** 专家ID */
    private Long expertId;

    /** 问题内容 */
    private String question;

    /** 专家解答 */
    private String answer;

    /** 状态：0待答 1已答 */
    private Integer status;

    /** 提问时间 */
    private LocalDateTime createTime;
}
