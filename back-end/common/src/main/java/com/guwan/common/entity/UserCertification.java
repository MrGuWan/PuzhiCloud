package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 实名认证表
 */
@Data
@TableName("user_certification")
public class UserCertification {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 认证类型：1个人 2企业 */
    private Integer certType;

    /** 身份证号 */
    private String idCard;

    /** 营业执照图片地址 */
    private String businessLicense;

    /** 基地证明材料地址 */
    private String baseProof;

    /** 状态：0待审 1通过 2驳回 */
    private Integer status;

    /** 审核人ID */
    private Long reviewerId;

    /** 审核时间 */
    private LocalDateTime reviewTime;

    /** 审核备注 */
    private String remark;
}
