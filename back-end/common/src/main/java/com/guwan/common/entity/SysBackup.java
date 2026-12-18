package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 备份记录表
 */
@Data
@TableName("sys_backup")
public class SysBackup {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 备份名称 */
    private String backupName;

    /** 备份文件存储路径 */
    private String backupPath;

    /** 备份大小（字节） */
    private Long backupSize;

    /** 备份时间 */
    private LocalDateTime backupTime;

    /** 状态：1成功 0失败 */
    private Integer status;
}
