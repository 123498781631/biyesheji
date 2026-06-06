package com.bilibili.controller;

import com.bilibili.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收藏控制器
 */
@RestController
@RequestMapping("/api/favorite")
@Tag(name = "收藏管理", description = "视频收藏功能")
@CrossOrigin
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     * 收藏视频
     * @param userId 用户ID
     * @param videoId 视频ID
     * @return 收藏结果
     */
    @PostMapping
    @Operation(summary = "收藏视频", description = "收藏指定视频")
    public ResponseEntity<?> favorite(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "视频ID", required = true) @RequestParam Long videoId) {
        boolean result = favoriteService.favorite(userId, videoId);
        if (result) {
            return ResponseEntity.ok("收藏成功");
        } else {
            return ResponseEntity.badRequest().body("已经收藏过");
        }
    }

    /**
     * 取消收藏
     * @param userId 用户ID
     * @param videoId 视频ID
     * @return 取消收藏结果
     */
    @DeleteMapping
    @Operation(summary = "取消收藏", description = "取消收藏指定视频")
    public ResponseEntity<?> unfavorite(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "视频ID", required = true) @RequestParam Long videoId) {
        boolean result = favoriteService.unfavorite(userId, videoId);
        if (result) {
            return ResponseEntity.ok("取消收藏成功");
        } else {
            return ResponseEntity.badRequest().body("尚未收藏");
        }
    }

    /**
     * 检查是否已收藏
     * @param userId 用户ID
     * @param videoId 视频ID
     * @return 是否已收藏
     */
    @GetMapping("/check")
    @Operation(summary = "检查是否已收藏", description = "检查用户是否已收藏指定视频")
    public ResponseEntity<?> isFavorited(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "视频ID", required = true) @RequestParam Long videoId) {
        boolean isFavorited = favoriteService.isFavorited(userId, videoId);
        return ResponseEntity.ok(isFavorited);
    }

    /**
     * 获取用户收藏的视频ID列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 收藏的视频ID列表
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户收藏列表", description = "获取用户收藏的视频ID列表")
    public ResponseEntity<?> getFavoritedVideos(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId,
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size) {
        List<Long> videoIds = favoriteService.getFavoritedVideoIds(userId, page, size);
        return ResponseEntity.ok(videoIds);
    }

    /**
     * 获取视频的收藏数
     * @param videoId 视频ID
     * @return 收藏数
     */
    @GetMapping("/count/{videoId}")
    @Operation(summary = "获取视频收藏数", description = "获取指定视频的收藏数")
    public ResponseEntity<?> getFavoriteCount(
            @Parameter(description = "视频ID", required = true) @PathVariable Long videoId) {
        Long count = favoriteService.getFavoriteCount(videoId);
        return ResponseEntity.ok(count);
    }
}
