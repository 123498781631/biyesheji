package com.bilibili.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 视频推荐实体类
 */
@Data
@TableName("video_recommendation")
public class VideoRecommendation implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 推荐ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 推荐类型
     * 1: 热门推荐
     * 2: 最新推荐
     * 3: 个性化推荐
     * 4: 相关推荐
     */
    private Integer type;
    
    /**
     * 视频ID
     */
    private Long videoId;
    
    /**
     * 用户ID（个性化推荐时使用）
     */
    private Long userId;
    
    /**
     * 相关视频ID（相关推荐时使用）
     */
    private Long relatedVideoId;
    
    /**
     * 推荐分数
     */
    private Float score;
    
    /**
     * 排序权重
     */
    private Integer weight;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
}