package com.bilibili.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 观看历史表实体类
 */
@Data
@TableName("watch_history")
public class WatchHistory implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 历史ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 视频ID
     */
    private Long videoId;
    
    /**
     * 观看进度(秒)
     */
    private Integer watchProgress;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 最后观看时间
     */
    private Date lastWatchTime;
}