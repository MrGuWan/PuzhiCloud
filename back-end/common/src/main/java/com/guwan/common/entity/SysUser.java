package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 用户表
 */
@Data
@TableName("sys_user")
public class SysUser {

    /** 用户主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录用户名 */
    private String username;

    /** 手机号，用于登录与验证 */
    private String phone;

    /** 密码加密串 */
    private String passwordHash;

    /** 真实姓名 */
    private String realName;

    /** 角色ID */
    private Long roleId;

    /** 信用评分 */
    private BigDecimal creditScore;

    /** 信用等级 */
    private String creditLevel;

    /** 账号状态：1正常 0禁用 */
    private Integer status;

    /** 注册时间 */
    private LocalDateTime createTime;
}
