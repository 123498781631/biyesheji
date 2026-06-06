package com.bilibili.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 点赞记录表实体类
 */
@Data
@TableName("like_record")
public class LikeRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 点赞ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 目标ID
     */
    private Long targetId;
    
    /**
     * 目标类型(1:视频, 2:评论)
     */
    private Integer targetType;
    
    /**
     * 创建时间
     */
    private Date createdAt;
}