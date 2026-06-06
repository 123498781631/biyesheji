package com.bilibili.controller;

import com.bilibili.service.WatchHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 观看历史控制器
 */
@RestController
@RequestMapping("/api/history")
@Tag(name = "观看历史管理", description = "视频观看历史功能")
@CrossOrigin
public class WatchHistoryController {

    @Autowired
    private WatchHistoryService watchHistoryService;

    /**
     * 获取用户的观看历史
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @param startTime 开始时间（可选，用于按时间段筛选）
     * @param endTime 结束时间（可选，用于按时间段筛选）
     * @return 观看历史列表
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户观看历史", description = "获取用户的观看历史记录，支持按时间段筛选")
    public ResponseEntity<?> getWatchHistory(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId,
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "开始时间，格式：yyyy-MM-dd HH:mm:ss", required = false) @RequestParam(required = false) String startTime,
            @Parameter(description = "结束时间，格式：yyyy-MM-dd HH:mm:ss", required = false) @RequestParam(required = false) String endTime) {
        // 调用服务层方法获取观看历史
        return ResponseEntity.ok(watchHistoryService.getWatchHistory(userId, page, size, startTime, endTime));
    }

    /**
     * 删除用户的特定观看历史
     * @param userId 用户ID
     * @param videoId 视频ID
     * @return 删除结果
     */
    @DeleteMapping("/user/{userId}/video/{videoId}")
    @Operation(summary = "删除特定观看历史", description = "删除用户对特定视频的观看历史")
    public ResponseEntity<?> deleteWatchHistory(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId,
            @Parameter(description = "视频ID", required = true) @PathVariable Long videoId) {
        boolean result = watchHistoryService.deleteHistory(userId, videoId);
        if (result) {
            return ResponseEntity.ok("删除成功");
        } else {
            return ResponseEntity.badRequest().body("删除失败");
        }
    }

    /**
     * 清空用户的观看历史
     * @param userId 用户ID
     * @return 清空结果
     */
    @DeleteMapping("/user/{userId}")
    @Operation(summary = "清空观看历史", description = "清空用户的所有观看历史")
    public ResponseEntity<?> clearWatchHistory(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId) {
        boolean result = watchHistoryService.clearWatchHistory(userId);
        if (result) {
            return ResponseEntity.ok("清空成功");
        } else {
            return ResponseEntity.badRequest().body("清空失败");
        }
    }
}
