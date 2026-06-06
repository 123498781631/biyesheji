package com.bilibili.controller;

import com.bilibili.service.LikeRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 点赞控制器
 */
@RestController
@RequestMapping("/api/like")
@Tag(name = "点赞管理", description = "视频和评论点赞功能")
@CrossOrigin
public class LikeController {

    @Autowired
    private LikeRecordService likeRecordService;

    /**
     * 点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型(1:视频, 2:评论)
     * @return 点赞结果
     */
    @PostMapping
    @Operation(summary = "点赞", description = "对视频或评论进行点赞")
    public ResponseEntity<?> like(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "目标ID", required = true) @RequestParam Long targetId,
            @Parameter(description = "目标类型(1:视频, 2:评论)", required = true) @RequestParam Integer targetType) {
        boolean result = likeRecordService.like(userId, targetId, targetType);
        if (result) {
            return ResponseEntity.ok("点赞成功");
        } else {
            return ResponseEntity.badRequest().body("已经点赞过");
        }
    }

    /**
     * 取消点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型(1:视频, 2:评论)
     * @return 取消点赞结果
     */
    @DeleteMapping
    @Operation(summary = "取消点赞", description = "取消对视频或评论的点赞")
    public ResponseEntity<?> unlike(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "目标ID", required = true) @RequestParam Long targetId,
            @Parameter(description = "目标类型(1:视频, 2:评论)", required = true) @RequestParam Integer targetType) {
        boolean result = likeRecordService.unlike(userId, targetId, targetType);
        if (result) {
            return ResponseEntity.ok("取消点赞成功");
        } else {
            return ResponseEntity.badRequest().body("尚未点赞");
        }
    }

    /**
     * 检查是否已点赞
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型(1:视频, 2:评论)
     * @return 是否已点赞
     */
    @GetMapping("/check")
    @Operation(summary = "检查是否已点赞", description = "检查用户是否已对视频或评论点赞")
    public ResponseEntity<?> isLiked(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "目标ID", required = true) @RequestParam Long targetId,
            @Parameter(description = "目标类型(1:视频, 2:评论)", required = true) @RequestParam Integer targetType) {
        boolean isLiked = likeRecordService.isLiked(userId, targetId, targetType);
        return ResponseEntity.ok(isLiked);
    }

    /**
     * 获取点赞数
     * @param targetId 目标ID
     * @param targetType 目标类型(1:视频, 2:评论)
     * @return 点赞数
     */
    @GetMapping("/count")
    @Operation(summary = "获取点赞数", description = "获取视频或评论的点赞数")
    public ResponseEntity<?> getLikeCount(
            @Parameter(description = "目标ID", required = true) @RequestParam Long targetId,
            @Parameter(description = "目标类型(1:视频, 2:评论)", required = true) @RequestParam Integer targetType) {
        Long count = likeRecordService.getLikeCount(targetId, targetType);
        return ResponseEntity.ok(count);
    }
}
