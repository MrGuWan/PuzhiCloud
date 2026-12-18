package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 发票表
 */
@Data
@TableName("invoice")
public class Invoice {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 发票抬头 */
    private String invoiceTitle;

    /** 纳税人识别号 */
    private String taxNo;

    /** 开票金额 */
    private BigDecimal amount;

    /** 电子发票文件地址 */
    private String fileUrl;

    /** 状态：0待开 1已开 2失败 */
    private Integer status;

    /** 申请时间 */
    private LocalDateTime createTime;
}
