package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 农事日志表
 */
@Data
@TableName("farm_log")
public class FarmLog {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 基地ID */
    private Long baseId;

    /** 操作人ID */
    private Long userId;

    /** 农事类型：播种/灌溉/施肥/用药 */
    private String logType;

    /** 操作内容 */
    private String content;

    /** 操作时间 */
    private LocalDateTime operateTime;

    /** 现场图片地址(JSON) */
    private String images;

    /** 记录时间 */
    private LocalDateTime createTime;
}
