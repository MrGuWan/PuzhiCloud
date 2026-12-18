package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 专家表
 */
@Data
@TableName("expert")
public class Expert {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 专家姓名 */
    private String name;

    /** 职称 */
    private String title;

    /** 擅长领域 */
    private String specialty;

    /** 联系电话 */
    private String phone;

    /** 状态：1在线 0离线 */
    private Integer status;
}
