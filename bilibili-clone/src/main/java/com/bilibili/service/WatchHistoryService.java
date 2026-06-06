package com.bilibili.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilibili.entity.WatchHistory;

import java.util.List;

/**
 * 观看历史服务接口
 */
public interface WatchHistoryService extends IService<WatchHistory> {
    
    /**
     * 记录观看历史
     * @param userId 用户ID
     * @param videoId 视频ID
     * @param watchProgress 观看进度(秒)
     * @return 记录结果
     */
    boolean recordHistory(Long userId, Long videoId, Integer watchProgress);
    
    /**
     * 获取用户的观看历史
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @param startTime 开始时间（可选，用于按时间段筛选）
     * @param endTime 结束时间（可选，用于按时间段筛选）
     * @return 观看历史列表
     */
    List<WatchHistory> getWatchHistory(Long userId, int page, int size, String startTime, String endTime);
    
    /**
     * 删除观看历史
     * @param userId 用户ID
     * @param videoId 视频ID
     * @return 删除结果
     */
    boolean deleteHistory(Long userId, Long videoId);
    
    /**
     * 清空用户的所有观看历史
     * @param userId 用户ID
     * @return 清空结果
     */
    boolean clearWatchHistory(Long userId);
    
    /**
     * 获取用户对特定视频的观看进度
     * @param userId 用户ID
     * @param videoId 视频ID
     * @return 观看进度(秒)
     */
    Integer getWatchProgress(Long userId, Long videoId);
}