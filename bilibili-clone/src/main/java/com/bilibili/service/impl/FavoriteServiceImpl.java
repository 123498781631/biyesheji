package com.bilibili.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.Favorite;
import com.bilibili.entity.Video;
import com.bilibili.mapper.FavoriteMapper;
import com.bilibili.service.FavoriteService;
import com.bilibili.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 收藏服务实现类
 */
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {
    
    @Autowired
    private FavoriteMapper favoriteMapper;
    
    @Autowired
    private VideoService videoService;
    
    @Transactional
    @Override
    public boolean favorite(Long userId, Long videoId) {
        // 检查是否已收藏
        if (isFavorited(userId, videoId)) {
            return false;
        }
        
        // 创建收藏记录
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setVideoId(videoId);
        
        // 保存收藏记录
        boolean result = save(favorite);
        if (result) {
            // 更新视频的收藏数
            updateVideoFavoriteCount(videoId, 1);
        }
        
        return result;
    }
    
    @Transactional
    @Override
    public boolean unfavorite(Long userId, Long videoId) {
        // 检查是否已收藏
        if (!isFavorited(userId, videoId)) {
            return false;
        }
        
        // 删除收藏记录
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("video_id", videoId);
        
        boolean result = remove(wrapper);
        if (result) {
            // 更新视频的收藏数
            updateVideoFavoriteCount(videoId, -1);
        }
        
        return result;
    }
    
    @Override
    public boolean isFavorited(Long userId, Long videoId) {
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("video_id", videoId);
        
        return count(wrapper) > 0;
    }
    
    @Override
    public List<Long> getFavoritedVideoIds(Long userId, int page, int size) {
        // 构建分页查询
        Page<Favorite> favoritePage = new Page<>(page, size);
        
        // 查询用户收藏的视频，按创建时间倒序排列
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .orderByDesc("created_at");
        
        // 执行分页查询
        Page<Favorite> result = page(favoritePage, wrapper);
        
        // 提取视频ID列表
        return result.getRecords().stream()
                .map(Favorite::getVideoId)
                .collect(Collectors.toList());
    }
    
    @Override
    public Long getFavoriteCount(Long videoId) {
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("video_id", videoId);
        
        return count(wrapper);
    }
    
    /**
     * 更新视频的收藏数
     * @param videoId 视频ID
     * @param increment 增量(1:增加, -1:减少)
     */
    private void updateVideoFavoriteCount(Long videoId, int increment) {
        // 获取当前视频信息
        Video video = videoService.getById(videoId);
        if (video == null) {
            return;
        }
        
        // 收藏数+1
        video.setFavoriteCount(video.getFavoriteCount() + increment);
        
        // 更新视频信息
        videoService.updateById(video);
    }
}