package com.bilibili.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bilibili.entity.Video;
import com.bilibili.service.VideoService;
import com.bilibili.service.WatchHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 视频控制器
 */
@RestController
@RequestMapping("/api/video")
@Tag(name = "视频管理", description = "视频上传、查询、更新和删除")
@CrossOrigin
public class VideoController {
    
    @Autowired
    private VideoService videoService;
    
    @Autowired
    private WatchHistoryService watchHistoryService;
    
    /**
     * 上传视频
     * @param video 视频信息
     * @return 上传结果
     */
    @PostMapping("/upload")
    @Operation(summary = "上传视频", description = "上传新视频，返回上传结果")
    public ResponseEntity<?> uploadVideo(@Parameter(description = "视频信息", required = true) @RequestBody Video video) {
        boolean result = videoService.upload(video);
        if (result) {
            return ResponseEntity.ok("视频上传成功，正在审核中");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("视频上传失败");
        }
    }
    
    /**
     * 获取推荐视频列表
     * @param page 页码
     * @param size 每页数量
     * @return 视频列表和总条数
     */
    @GetMapping("/recommend")
    @CrossOrigin
    @Operation(summary = "获取推荐视频", description = "获取系统推荐的视频列表")
    public ResponseEntity<?> getRecommendVideos(
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page, 
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size) {
        Page<Video> result = videoService.getRecommendVideos(page, size);
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        return ResponseEntity.ok(response);
    }
    
    /**
     * 根据分类获取视频列表
     * @param categoryId 分类ID
     * @param page 页码
     * @param size 每页数量
     * @return 视频列表和总条数
     */
    @GetMapping("/category/{categoryId}")
    @Operation(summary = "按分类获取视频", description = "根据分类ID获取视频列表")
    public ResponseEntity<?> getVideosByCategory(
            @Parameter(description = "分类ID", required = true) @PathVariable Long categoryId, 
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page, 
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size) {
        Page<Video> result = videoService.getVideosByCategory(categoryId, page, size);
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        return ResponseEntity.ok(response);
    }
    
    /**
     * 根据用户ID获取视频列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 视频列表和总条数
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "按用户获取视频", description = "根据用户ID获取视频列表")
    public ResponseEntity<?> getVideosByUserId(
            @Parameter(description = "用户ID", required = true) @PathVariable Long userId, 
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page, 
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size) {
        Page<Video> result = videoService.getVideosByUserId(userId, page, size);
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取视频详情
     * @param id 视频ID
     * @return 视频详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取视频详情", description = "根据视频ID获取视频详情，并增加播放量")
    public ResponseEntity<?> getVideoDetail(@Parameter(description = "视频ID", required = true) @PathVariable Long id) {
        Video video = videoService.getById(id);
        if (video != null) {
            // 增加播放量
            videoService.incrementViewCount(id);
            return ResponseEntity.ok(video);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("视频不存在");
        }
    }
    
    /**
     * 搜索视频
     * @param keyword 关键词
     * @param page 页码
     * @param size 每页数量
     * @return 视频列表和总条数
     */
    @GetMapping("/search")
    @Operation(summary = "搜索视频", description = "根据关键词搜索视频")
    public ResponseEntity<?> searchVideos(
            @Parameter(description = "搜索关键词", required = true) @RequestParam String keyword, 
            @Parameter(description = "页码，默认1", required = false) @RequestParam(defaultValue = "1") int page, 
            @Parameter(description = "每页数量，默认10", required = false) @RequestParam(defaultValue = "10") int size) {
        Page<Video> result = videoService.searchVideos(keyword, page, size);
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        return ResponseEntity.ok(response);
    }
    
    /**
     * 更新视频信息
     * @param id 视频ID
     * @param video 视频信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新视频信息", description = "根据视频ID更新视频信息")
    public ResponseEntity<?> updateVideo(
            @Parameter(description = "视频ID", required = true) @PathVariable Long id,
            @Parameter(description = "更新的视频信息", required = true) @RequestBody Video video) {
        video.setId(id);
        boolean result = videoService.updateById(video);
        if (result) {
            return ResponseEntity.ok("视频更新成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("视频更新失败");
        }
    }
    
    /**
     * 删除视频
     * @param id 视频ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除视频", description = "根据视频ID删除视频")
    public ResponseEntity<?> deleteVideo(@Parameter(description = "视频ID", required = true) @PathVariable Long id) {
        boolean result = videoService.removeById(id);
        if (result) {
            return ResponseEntity.ok("视频删除成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("视频删除失败");
        }
    }
    
    /**
     * 记录视频观看历史
     * @param userId 用户ID
     * @param videoId 视频ID
     * @param watchProgress 观看进度(秒)
     * @return 记录结果
     */
    @PostMapping("/view")
    @Operation(summary = "记录视频观看历史", description = "记录用户观看视频的历史记录")
    public ResponseEntity<?> recordViewHistory(
            @Parameter(description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(description = "视频ID", required = true) @RequestParam Long videoId,
            @Parameter(description = "观看进度(秒)", required = true) @RequestParam Integer watchProgress) {
        boolean result = watchHistoryService.recordHistory(userId, videoId, watchProgress);
        if (result) {
            return ResponseEntity.ok("观看历史记录成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("观看历史记录失败");
        }
    }
}