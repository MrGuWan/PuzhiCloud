package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 品牌授权企业表
 */
@Data
@TableName("gi_authorized_enterprise")
public class GiAuthorizedEnterprise {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 地理标志ID */
    private Long certId;

    /** 获授权企业ID */
    private Long enterpriseId;

    /** 授权编号 */
    private String authNo;

    /** 授权产品与范围 */
    private String authScope;

    /** 授权起始日 */
    private LocalDate authStart;

    /** 授权到期日 */
    private LocalDate authEnd;

    /** 状态：1有效 2暂停 3到期 */
    private Integer status;

    /** 登记时间 */
    private LocalDateTime createTime;
}
