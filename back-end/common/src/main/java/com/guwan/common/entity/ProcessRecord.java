package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 加工记录表
 */
@Data
@TableName("process_record")
public class ProcessRecord {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 批次ID */
    private Long batchId;

    /** 加工环节 */
    private String processType;

    /** 加工时间 */
    private LocalDateTime processTime;

    /** 使用设备 */
    private String equipment;

    /** 责任人 */
    private String operator;

    /** 备注 */
    private String remark;
}
