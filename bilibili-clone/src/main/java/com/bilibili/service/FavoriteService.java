package com.bilibili.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilibili.entity.Favorite;

import java.util.List;

/**
 * 收藏服务接口
 */
public interface FavoriteService extends IService<Favorite> {
    
    /**
     * 收藏视频
     * @param userId 用户ID
     * @param videoId 视频ID
     * @return 收藏结果
     */
    boolean favorite(Long userId, Long videoId);
    
    /**
     * 取消收藏
     * @param userId 用户ID
     * @param videoId 视频ID
     * @return 取消收藏结果
     */
    boolean unfavorite(Long userId, Long videoId);
    
    /**
     * 检查是否已收藏
     * @param userId 用户ID
     * @param videoId 视频ID
     * @return 是否已收藏
     */
    boolean isFavorited(Long userId, Long videoId);
    
    /**
     * 获取用户收藏的视频列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 收藏的视频列表
     */
    List<Long> getFavoritedVideoIds(Long userId, int page, int size);
    
    /**
     * 获取视频的收藏数
     * @param videoId 视频ID
     * @return 收藏数
     */
    Long getFavoriteCount(Long videoId);
}