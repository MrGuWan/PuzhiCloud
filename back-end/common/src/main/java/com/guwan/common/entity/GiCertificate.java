package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 地理标志证书表
 */
@Data
@TableName("gi_certificate")
public class GiCertificate {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 地理标志证书编号 */
    private String certNo;

    /** 地理标志名称（丰顺灵芝·埔寨） */
    private String giName;

    /** 标志类型：地理标志保护产品/证明商标 */
    private String certType;

    /** 发证机关 */
    private String authority;

    /** 核定使用范围 */
    private String certScope;

    /** 产地范围（村/镇） */
    private String originRegion;

    /** 产地环境与品质特征档案 */
    private String originDesc;

    /** 发证日期 */
    private LocalDate issueDate;

    /** 有效期至 */
    private LocalDate validUntil;

    /** 状态：1有效 0失效 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
