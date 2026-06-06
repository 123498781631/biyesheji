package com.bilibili.service;

import com.bilibili.entity.Video;
import com.bilibili.service.impl.VideoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 视频服务单元测试
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class VideoServiceTest {
    
    @Autowired
    private VideoService videoService;
    
    /**
     * 测试视频上传功能
     */
    @Test
    public void testUpload() {
        Video video = new Video();
        video.setTitle("测试视频");
        video.setDescription("这是一个测试视频");
        video.setUserId(1L);
        video.setCategoryId(1L);
        video.setVideoUrl("http://example.com/video.mp4");
        video.setCoverUrl("http://example.com/cover.jpg");
        video.setDuration(60); // 设置视频时长
        
        boolean result = videoService.upload(video);
        assertTrue(result, "视频上传失败");
        assertNotNull(video.getId(), "视频ID未生成");
    }
    
    /**
     * 测试获取推荐视频列表
     */
    @Test
    public void testGetRecommendVideos() {
        int page = 1;
        int size = 10;
        
        // 调用方法获取推荐视频列表
        assertNotNull(videoService.getRecommendVideos(page, size), "获取推荐视频失败");
    }
    
    /**
     * 测试获取待审核视频列表
     */
    @Test
    public void testGetPendingVideos() {
        int page = 1;
        int size = 10;
        
        // 调用方法获取待审核视频列表
        assertNotNull(videoService.getPendingVideos(page, size), "获取待审核视频失败");
    }
    
    /**
     * 测试视频审核功能
     */
    @Test
    public void testAuditVideo() {
        // 首先上传一个测试视频
        Video video = new Video();
        video.setTitle("待审核测试视频");
        video.setDescription("这是一个待审核的测试视频");
        video.setUserId(1L);
        video.setCategoryId(1L);
        video.setVideoUrl("http://example.com/video2.mp4");
        video.setCoverUrl("http://example.com/cover2.jpg");
        video.setDuration(60); // 设置视频时长
        
        boolean uploadResult = videoService.upload(video);
        assertTrue(uploadResult, "视频上传失败");
        
        // 审核视频
        boolean auditResult = videoService.auditVideo(video.getId(), 1);
        assertTrue(auditResult, "视频审核失败");
        
        // 验证视频状态是否已更新
        Video updatedVideo = videoService.getById(video.getId());
        assertEquals(1, updatedVideo.getStatus(), "视频状态更新失败");
    }
    
    /**
     * 测试视频下架功能
     */
    @Test
    public void testTakeDownVideo() {
        // 首先上传一个测试视频
        Video video = new Video();
        video.setTitle("待下架测试视频");
        video.setDescription("这是一个待下架的测试视频");
        video.setUserId(1L);
        video.setCategoryId(1L);
        video.setVideoUrl("http://example.com/video3.mp4");
        video.setCoverUrl("http://example.com/cover3.jpg");
        video.setDuration(60); // 设置视频时长
        
        boolean uploadResult = videoService.upload(video);
        assertTrue(uploadResult, "视频上传失败");
        
        // 下架视频
        boolean takeDownResult = videoService.takeDownVideo(video.getId());
        assertTrue(takeDownResult, "视频下架失败");
        
        // 验证视频状态是否已更新
        Video updatedVideo = videoService.getById(video.getId());
        assertEquals(3, updatedVideo.getStatus(), "视频状态更新失败");
    }
}