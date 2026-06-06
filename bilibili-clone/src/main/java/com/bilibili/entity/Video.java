package com.bilibili.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 视频实体类
 */
@Data
@TableName("video")
public class Video implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 视频ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 上传者ID
     */
    private Long userId;
    
    /**
     * 视频标题
     */
    private String title;
    
    /**
     * 视频描述
     */
    private String description;
    
    /**
     * 封面图URL
     */
    private String coverUrl;
    
    /**
     * 视频文件URL
     */
    private String videoUrl;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 标签(逗号分隔)
     */
    private String tags;
    
    /**
     * 视频时长(秒)
     */
    private Integer duration;
    
    /**
     * 播放量
     */
    private Long viewCount;
    
    /**
     * 点赞数
     */
    private Long likeCount;
    
    /**
     * 评论数
     */
    private Long commentCount;
    
    /**
     * 收藏数
     */
    private Long favoriteCount;
    
    /**
     * 状态(0:待审核, 1:审核通过, 2:审核失败, 3:下架)
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
}