package com.bilibili.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bilibili.entity.Video;

import java.util.List;

/**
 * 视频服务接口
 */
public interface VideoService extends IService<Video> {
    
    /**
     * 上传视频
     * @param video 视频信息
     * @return 上传结果
     */
    boolean upload(Video video);
    
    /**
     * 获取推荐视频列表
     * @param page 页码
     * @param size 每页数量
     * @return 视频分页结果
     */
    Page<Video> getRecommendVideos(int page, int size);
    
    /**
     * 根据分类获取视频列表
     * @param categoryId 分类ID
     * @param page 页码
     * @param size 每页数量
     * @return 视频分页结果
     */
    Page<Video> getVideosByCategory(Long categoryId, int page, int size);
    
    /**
     * 根据用户ID获取视频列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 视频分页结果
     */
    Page<Video> getVideosByUserId(Long userId, int page, int size);
    
    /**
     * 增加视频播放量
     * @param videoId 视频ID
     * @return 增加后的播放量
     */
    Long incrementViewCount(Long videoId);
    
    /**
     * 搜索视频
     * @param keyword 关键词
     * @param page 页码
     * @param size 每页数量
     * @return 视频分页结果
     */
    Page<Video> searchVideos(String keyword, int page, int size);
    
    /**
     * 获取待审核视频列表
     * @param page 页码
     * @param size 每页数量
     * @return 待审核视频分页结果
     */
    Page<Video> getPendingVideos(int page, int size);
    
    /**
     * 审核视频
     * @param videoId 视频ID
     * @param status 审核结果（1:通过, 2:拒绝）
     * @return 审核结果
     */
    boolean auditVideo(Long videoId, Integer status);
    
    /**
     * 获取所有视频列表（用于管理）
     * @param page 页码
     * @param size 每页数量
     * @return 视频分页结果
     */
    Page<Video> getAllVideos(int page, int size);
    
    /**
     * 下架视频
     * @param videoId 视频ID
     * @return 下架结果
     */
    boolean takeDownVideo(Long videoId);
}