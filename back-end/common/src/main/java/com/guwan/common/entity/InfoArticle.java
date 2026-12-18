package com.guwan.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 资讯政策表
 */
@Data
@TableName("info_article")
public class InfoArticle {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 资讯/政策标题 */
    private String title;

    /** 类型：1产业资讯 2政策法规 */
    private Integer articleType;

    /** 内容分类 */
    private String category;

    /** 正文内容 */
    private String content;

    /** 封面图片地址 */
    private String imageUrl;

    /** 附件下载地址（政策文件） */
    private String fileUrl;

    /** 发布时间 */
    private LocalDateTime publishTime;

    /** 状态：1发布 0草稿 */
    private Integer status;
}
