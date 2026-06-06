package com.bilibili.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.WatchHistory;
import com.bilibili.mapper.WatchHistoryMapper;
import com.bilibili.service.WatchHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 观看历史服务实现类
 */
@Service
public class WatchHistoryServiceImpl extends ServiceImpl<WatchHistoryMapper, WatchHistory> implements WatchHistoryService {
    
    @Autowired
    private WatchHistoryMapper watchHistoryMapper;
    
    @Override
    public boolean recordHistory(Long userId, Long videoId, Integer watchProgress) {
        // 查询是否已存在观看记录
        QueryWrapper<WatchHistory> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("video_id", videoId);
        
        WatchHistory existingHistory = getOne(wrapper);
        
        if (existingHistory != null) {
            // 更新现有记录
            existingHistory.setWatchProgress(watchProgress);
            existingHistory.setLastWatchTime(new Date());
            return updateById(existingHistory);
        } else {
            // 创建新记录
            WatchHistory watchHistory = new WatchHistory();
            watchHistory.setUserId(userId);
            watchHistory.setVideoId(videoId);
            watchHistory.setWatchProgress(watchProgress);
            watchHistory.setLastWatchTime(new Date());
            return save(watchHistory);
        }
    }
    
    @Override
    public List<WatchHistory> getWatchHistory(Long userId, int page, int size, String startTime, String endTime) {
        // 构建分页查询
        Page<WatchHistory> historyPage = new Page<>(page, size);
        
        // 查询用户的观看历史，按创建时间倒序排列
        QueryWrapper<WatchHistory> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .orderByDesc("created_at");
        
        // 添加时间范围条件（如果提供了开始和结束时间）
        if (startTime != null && !startTime.isEmpty()) {
            wrapper.ge("last_watch_time", startTime);
        }
        
        if (endTime != null && !endTime.isEmpty()) {
            wrapper.le("last_watch_time", endTime);
        }
        
        // 执行分页查询
        Page<WatchHistory> result = page(historyPage, wrapper);
        return result.getRecords();
    }
    
    @Override
    public boolean deleteHistory(Long userId, Long videoId) {
        // 删除指定用户对特定视频的观看历史
        QueryWrapper<WatchHistory> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("video_id", videoId);
        
        return remove(wrapper);
    }
    
    @Override
    public boolean clearWatchHistory(Long userId) {
        // 清空用户的所有观看历史
        QueryWrapper<WatchHistory> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        
        return remove(wrapper);
    }
    
    @Override
    public Integer getWatchProgress(Long userId, Long videoId) {
        // 查询用户对特定视频的观看进度
        QueryWrapper<WatchHistory> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("video_id", videoId);
        
        WatchHistory watchHistory = getOne(wrapper);
        return watchHistory != null ? watchHistory.getWatchProgress() : 0;
    }
}