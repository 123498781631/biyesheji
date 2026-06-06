package com.bilibili.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 弹幕实体类
 */
@Data
@TableName("danmu")
public class Danmu implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 弹幕ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 视频ID
     */
    private Long videoId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 弹幕内容
     */
    private String content;
    
    /**
     * 弹幕出现时间（秒）
     */
    private Float time;
    
    /**
     * 弹幕颜色
     */
    private String color;
    
    /**
     * 弹幕类型
     * 0: 普通弹幕
     * 1: 顶部弹幕
     * 2: 底部弹幕
     */
    private Integer type;
    
    /**
     * 弹幕状态
     * 0: 待审核
     * 1: 正常
     * 2: 已屏蔽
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