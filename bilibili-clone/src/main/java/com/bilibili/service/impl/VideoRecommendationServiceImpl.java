package com.bilibili.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.VideoRecommendation;
import com.bilibili.mapper.VideoRecommendationMapper;
import com.bilibili.service.VideoRecommendationService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 视频推荐服务实现类
 */
@Service
public class VideoRecommendationServiceImpl extends ServiceImpl<VideoRecommendationMapper, VideoRecommendation> implements VideoRecommendationService {

    @Override
    public List<Long> getHotRecommendations(int page, int size) {
        // 实现热门推荐逻辑
        // 这里可以根据score和weight进行排序
        return this.baseMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<VideoRecommendation>()
                        .eq("type", 1)
                        .orderByDesc("score", "weight")
                        .orderByAsc("created_at")
                        .select("video_id")
                        .last("LIMIT " + (page - 1) * size + ", " + size)
        ).stream().map(VideoRecommendation::getVideoId).collect(Collectors.toList());
    }

    @Override
    public List<Long> getLatestRecommendations(int page, int size) {
        // 实现最新推荐逻辑
        // 这里可以根据createdAt进行排序
        return this.baseMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<VideoRecommendation>()
                        .eq("type", 2)
                        .orderByDesc("created_at")
                        .select("video_id")
                        .last("LIMIT " + (page - 1) * size + ", " + size)
        ).stream().map(VideoRecommendation::getVideoId).collect(Collectors.toList());
    }

    @Override
    public List<Long> getPersonalRecommendations(Long userId, int page, int size) {
        // 实现个性化推荐逻辑
        // 这里可以根据用户的观看历史、点赞记录等进行推荐
        return this.baseMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<VideoRecommendation>()
                        .eq("type", 3)
                        .eq("user_id", userId)
                        .orderByDesc("score", "weight")
                        .select("video_id")
                        .last("LIMIT " + (page - 1) * size + ", " + size)
        ).stream().map(VideoRecommendation::getVideoId).collect(Collectors.toList());
    }

    @Override
    public List<Long> getRelatedRecommendations(Long videoId, int page, int size) {
        // 实现相关推荐逻辑
        // 这里可以根据视频的分类、标签等进行推荐
        return this.baseMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<VideoRecommendation>()
                        .eq("type", 4)
                        .eq("related_video_id", videoId)
                        .orderByDesc("score", "weight")
                        .select("video_id")
                        .last("LIMIT " + (page - 1) * size + ", " + size)
        ).stream().map(VideoRecommendation::getVideoId).collect(Collectors.toList());
    }

    @Override
    public boolean updateRecommendationScore(Long videoId, Float score) {
        // 实现更新推荐分数逻辑
        VideoRecommendation recommendation = new VideoRecommendation();
        recommendation.setScore(score);
        return this.baseMapper.update(recommendation, 
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<VideoRecommendation>()
                        .eq("video_id", videoId)) > 0;
    }

    @Override
    public boolean addRecommendation(VideoRecommendation recommendation) {
        // 实现添加推荐逻辑
        return save(recommendation);
    }

    @Override
    public boolean deleteRecommendation(Long videoId) {
        // 实现删除推荐逻辑
        return remove(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<VideoRecommendation>()
                        .eq("video_id", videoId)
        );
    }
}