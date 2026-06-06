package com.bilibili.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilibili.entity.VideoRecommendation;

import java.util.List;

/**
 * 视频推荐服务接口
 */
public interface VideoRecommendationService extends IService<VideoRecommendation> {
    
    /**
     * 获取热门视频推荐
     * @param page 页码
     * @param size 每页数量
     * @return 推荐视频ID列表
     */
    List<Long> getHotRecommendations(int page, int size);
    
    /**
     * 获取最新视频推荐
     * @param page 页码
     * @param size 每页数量
     * @return 推荐视频ID列表
     */
    List<Long> getLatestRecommendations(int page, int size);
    
    /**
     * 获取个性化视频推荐
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 推荐视频ID列表
     */
    List<Long> getPersonalRecommendations(Long userId, int page, int size);
    
    /**
     * 获取相关视频推荐
     * @param videoId 视频ID
     * @param page 页码
     * @param size 每页数量
     * @return 推荐视频ID列表
     */
    List<Long> getRelatedRecommendations(Long videoId, int page, int size);
    
    /**
     * 更新视频推荐分数
     * @param videoId 视频ID
     * @param score 推荐分数
     * @return 更新结果
     */
    boolean updateRecommendationScore(Long videoId, Float score);
    
    /**
     * 添加视频推荐
     * @param recommendation 推荐信息
     * @return 添加结果
     */
    boolean addRecommendation(VideoRecommendation recommendation);
    
    /**
     * 删除视频推荐
     * @param videoId 视频ID
     * @return 删除结果
     */
    boolean deleteRecommendation(Long videoId);
}