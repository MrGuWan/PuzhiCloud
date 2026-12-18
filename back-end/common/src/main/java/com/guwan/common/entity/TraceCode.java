package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 溯源码表
 */
@Data
@TableName("trace_code")
public class TraceCode {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 批次ID */
    private Long batchId;

    /** 唯一溯源编码 */
    @TableField("trace_code")
    private String traceCode;

    /** 二维码图片地址 */
    private String qrUrl;

    /** 扫码查询次数 */
    private Integer scanCount;

    /** 生成时间 */
    private LocalDateTime createTime;
}
