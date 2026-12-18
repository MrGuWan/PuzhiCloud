package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 直播表
 */
@Data
@TableName("live_stream")
public class LiveStream {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 直播标题 */
    private String title;

    /** 主播ID */
    private Long anchorId;

    /** 直播推流/播放地址 */
    private String streamUrl;

    /** 挂链商品ID列表 */
    private String productIds;

    /** 开播时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 状态：0预告 1直播中 2回放 */
    private Integer status;
}
