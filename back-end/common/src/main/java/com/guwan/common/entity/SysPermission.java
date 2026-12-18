package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 权限表
 */
@Data
@TableName("sys_permission")
public class SysPermission {

    /** 权限主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 权限名称 */
    private String permName;

    /** 权限编码 */
    private String permCode;

    /** 菜单路由地址 */
    private String menuUrl;

    /** 类型：1菜单 2按钮 */
    private Integer permType;

    /** 父级权限ID */
    private Long parentId;
}
