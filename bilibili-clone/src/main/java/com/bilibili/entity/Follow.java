package com.bilibili.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 关注表实体类
 */
@Data
@TableName("follow")
public class Follow implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 关注ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 粉丝ID
     */
    private Long followerId;
    
    /**
     * 被关注者ID
     */
    private Long followeeId;
    
    /**
     * 创建时间
     */
    private Date createdAt;
}