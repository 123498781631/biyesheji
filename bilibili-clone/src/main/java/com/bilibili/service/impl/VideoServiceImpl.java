package com.bilibili.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.Category;
import com.bilibili.entity.Video;
import com.bilibili.entity.VideoTranscodeMessage;
import com.bilibili.mapper.CategoryMapper;
import com.bilibili.mapper.VideoMapper;
import com.bilibili.producer.VideoTranscodeProducer;
import com.bilibili.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 视频服务实现类
 */
@Service
public class VideoServiceImpl extends ServiceImpl<VideoMapper, Video> implements VideoService {
    
    @Autowired
    private VideoMapper videoMapper;
    
    @Autowired(required = false)
    private VideoTranscodeProducer videoTranscodeProducer;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Override
    public boolean upload(Video video) {
        try {
            // 设置默认值
            video.setViewCount(0L);
            video.setLikeCount(0L);
            video.setCommentCount(0L);
            video.setFavoriteCount(0L);
            video.setStatus(0); // 待审核状态
            
            // 为必填字段设置默认值
            if (video.getCoverUrl() == null) {
                video.setCoverUrl("");
            }
            if (video.getVideoUrl() == null) {
                video.setVideoUrl("");
            }
            if (video.getTags() == null) {
                video.setTags("");
            }
            if (video.getDuration() == null) {
                video.setDuration(0);
            }
            
            // 保存视频信息
            boolean result = save(video);
            
            if (result && videoTranscodeProducer != null) {
                try {
                    // 发送视频转码消息
                    VideoTranscodeMessage message = new VideoTranscodeMessage();
                    message.setVideoId(video.getId());
                    message.setOriginalVideoUrl(video.getVideoUrl());
                    message.setUserId(video.getUserId());
                    message.setTitle(video.getTitle());
                    
                    videoTranscodeProducer.sendTranscodeMessage(message);
                } catch (Exception e) {
                    // 发送消息失败不影响视频上传结果，记录日志即可
                    e.printStackTrace();
                }
            }
            
            return result;
        } catch (Exception e) {
            // 捕获所有异常，返回false表示上传失败
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public Page<Video> getRecommendVideos(int page, int size) {
        // 构建分页查询
        Page<Video> videoPage = new Page<>(page, size);
        
        // 查询审核通过的视频，按创建时间倒序排列
        QueryWrapper<Video> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1) // 审核通过
               .orderByDesc("created_at");
        
        // 执行分页查询
        return page(videoPage, wrapper);
    }
    
    @Override
    public Page<Video> getVideosByCategory(Long categoryId, int page, int size) {
        // 构建分页查询
        Page<Video> videoPage = new Page<>(page, size);
        
        // 查询指定分类下审核通过的视频，按创建时间倒序排列
        QueryWrapper<Video> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1) // 审核通过
               .eq("category_id", categoryId)
               .orderByDesc("created_at");
        
        // 执行分页查询
        return page(videoPage, wrapper);
    }
    
    @Override
    public Page<Video> getVideosByUserId(Long userId, int page, int size) {
        // 构建分页查询
        Page<Video> videoPage = new Page<>(page, size);
        
        // 查询指定用户上传的视频，按创建时间倒序排列
        QueryWrapper<Video> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .orderByDesc("created_at");
        
        // 执行分页查询
        return page(videoPage, wrapper);
    }
    
    @Override
    public Long incrementViewCount(Long videoId) {
        // 获取当前视频信息
        Video video = getById(videoId);
        if (video == null) {
            return 0L;
        }
        
        // 播放量+1
        video.setViewCount(video.getViewCount() + 1);
        
        // 更新视频信息
        updateById(video);
        
        // 返回更新后的播放量
        return video.getViewCount();
    }
    
    @Override
    public Page<Video> searchVideos(String keyword, int page, int size) {
        // 构建分页查询
        Page<Video> videoPage = new Page<>(page, size);
        
        // 搜索标题或描述包含关键词的视频，按创建时间倒序排列
        QueryWrapper<Video> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1) // 审核通过
               .and(w -> w.like("title", keyword).or().like("description", keyword))
               .orderByDesc("created_at");
        
        // 执行分页查询
        return page(videoPage, wrapper);
    }
    
    @Override
    public Page<Video> getPendingVideos(int page, int size) {
        // 构建分页查询
        Page<Video> videoPage = new Page<>(page, size);
        
        // 查询待审核状态的视频，按创建时间倒序排列
        QueryWrapper<Video> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 0) // 待审核
               .orderByDesc("created_at");
        
        // 执行分页查询
        return page(videoPage, wrapper);
    }
    
    @Override
    public boolean auditVideo(Long videoId, Integer status) {
        // 获取视频信息
        Video video = getById(videoId);
        if (video == null) {
            return false;
        }
        
        // 更新视频状态
        video.setStatus(status);
        return updateById(video);
    }
    
    @Override
    public Page<Video> getAllVideos(int page, int size) {
        // 构建分页查询
        Page<Video> videoPage = new Page<>(page, size);
        
        // 查询所有视频，按创建时间倒序排列
        QueryWrapper<Video> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("created_at");
        
        // 执行分页查询
        return page(videoPage, wrapper);
    }
    
    @Override
    public boolean takeDownVideo(Long videoId) {
        // 获取视频信息
        Video video = getById(videoId);
        if (video == null) {
            return false;
        }
        
        // 更新视频状态为下架
        video.setStatus(3); // 下架状态
        return updateById(video);
    }
}