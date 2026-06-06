package com.bilibili.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 视频转码消息实体类
 */
@Data
public class VideoTranscodeMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 视频ID
     */
    private Long videoId;
    
    /**
     * 原视频URL
     */
    private String originalVideoUrl;
    
    /**
     * 上传者ID
     */
    private Long userId;
    
    /**
     * 视频标题
     */
    private String title;
}