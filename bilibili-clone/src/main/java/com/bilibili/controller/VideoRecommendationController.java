package com.bilibili.controller;

import com.bilibili.entity.VideoRecommendation;
import com.bilibili.service.VideoRecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 视频推荐控制器
 */
@RestController
@RequestMapping("/api/recommendation")
@Tag(name = "视频推荐", description = "热门、最新、个性化、相关视频推荐")
@CrossOrigin
public class VideoRecommendationController {

    @Autowired
    private VideoRecommendationService videoRecommendationService;

    /**
     * 获取热门视频推荐
     */
    @GetMapping("/hot")
    @Operation(summary = "获取热门视频推荐", description = "根据视频热度获取推荐视频ID列表")
    public List<Long> getHotRecommendations(
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size) {
        return videoRecommendationService.getHotRecommendations(page, size);
    }

    /**
     * 获取最新视频推荐
     */
    @GetMapping("/latest")
    @Operation(summary = "获取最新视频推荐", description = "根据视频发布时间获取推荐视频ID列表")
    public List<Long> getLatestRecommendations(
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size) {
        return videoRecommendationService.getLatestRecommendations(page, size);
    }

    /**
     * 获取个性化视频推荐
     */
    @GetMapping("/personalized")
    @Operation(summary = "获取个性化视频推荐", description = "根据用户兴趣获取推荐视频ID列表")
    public List<Long> getPersonalRecommendations(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size) {
        return videoRecommendationService.getPersonalRecommendations(userId, page, size);
    }

    /**
     * 获取相关视频推荐
     */
    @GetMapping("/related")
    @Operation(summary = "获取相关视频推荐", description = "根据指定视频获取相关推荐视频ID列表")
    public List<Long> getRelatedRecommendations(
            @Parameter(description = "视频ID", required = true) @RequestParam Long videoId,
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size) {
        return videoRecommendationService.getRelatedRecommendations(videoId, page, size);
    }

    /**
     * 更新视频推荐分数
     */
    @PutMapping("/score")
    @Operation(summary = "更新视频推荐分数", description = "更新指定视频的推荐分数")
    public boolean updateRecommendationScore(
            @Parameter(description = "视频ID", required = true) @RequestParam Long videoId,
            @Parameter(description = "推荐分数", required = true) @RequestParam Float score) {
        return videoRecommendationService.updateRecommendationScore(videoId, score);
    }

    /**
     * 添加视频推荐
     */
    @PostMapping
    @Operation(summary = "添加视频推荐", description = "添加新的视频推荐记录")
    public boolean addRecommendation(
            @Parameter(description = "视频推荐信息", required = true) @RequestBody VideoRecommendation recommendation) {
        return videoRecommendationService.addRecommendation(recommendation);
    }

    /**
     * 删除视频推荐
     */
    @DeleteMapping
    @Operation(summary = "删除视频推荐", description = "删除指定视频的推荐记录")
    public boolean deleteRecommendation(
            @Parameter(description = "视频ID", required = true) @RequestParam Long videoId) {
        return videoRecommendationService.deleteRecommendation(videoId);
    }
}