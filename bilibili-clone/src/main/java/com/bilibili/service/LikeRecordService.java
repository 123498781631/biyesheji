package com.bilibili.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilibili.entity.LikeRecord;

/**
 * 点赞记录服务接口
 */
public interface LikeRecordService extends IService<LikeRecord> {
    
    /**
     * 点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型(1:视频, 2:评论)
     * @return 点赞结果
     */
    boolean like(Long userId, Long targetId, Integer targetType);
    
    /**
     * 取消点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型(1:视频, 2:评论)
     * @return 取消点赞结果
     */
    boolean unlike(Long userId, Long targetId, Integer targetType);
    
    /**
     * 检查是否已点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型(1:视频, 2:评论)
     * @return 是否已点赞
     */
    boolean isLiked(Long userId, Long targetId, Integer targetType);
    
    /**
     * 获取点赞数
     * @param targetId 目标ID
     * @param targetType 目标类型(1:视频, 2:评论)
     * @return 点赞数
     */
    Long getLikeCount(Long targetId, Integer targetType);
}