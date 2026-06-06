package com.bilibili.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.LikeRecord;
import com.bilibili.entity.Video;
import com.bilibili.mapper.LikeRecordMapper;
import com.bilibili.service.CommentService;
import com.bilibili.service.LikeRecordService;
import com.bilibili.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 点赞记录服务实现类
 */
@Service
public class LikeRecordServiceImpl extends ServiceImpl<LikeRecordMapper, LikeRecord> implements LikeRecordService {
    
    @Autowired
    private LikeRecordMapper likeRecordMapper;
    
    @Autowired
    private VideoService videoService;
    
    @Autowired
    private CommentService commentService;
    
    @Transactional
    @Override
    public boolean like(Long userId, Long targetId, Integer targetType) {
        // 检查是否已点赞
        if (isLiked(userId, targetId, targetType)) {
            return false;
        }
        
        // 创建点赞记录
        LikeRecord likeRecord = new LikeRecord();
        likeRecord.setUserId(userId);
        likeRecord.setTargetId(targetId);
        likeRecord.setTargetType(targetType);
        
        // 保存点赞记录
        boolean result = save(likeRecord);
        if (result) {
            // 更新目标对象的点赞数
            updateLikeCount(targetId, targetType, 1);
        }
        
        return result;
    }
    
    @Transactional
    @Override
    public boolean unlike(Long userId, Long targetId, Integer targetType) {
        // 检查是否已点赞
        if (!isLiked(userId, targetId, targetType)) {
            return false;
        }
        
        // 删除点赞记录
        QueryWrapper<LikeRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("target_id", targetId)
               .eq("target_type", targetType);
        
        boolean result = remove(wrapper);
        if (result) {
            // 更新目标对象的点赞数
            updateLikeCount(targetId, targetType, -1);
        }
        
        return result;
    }
    
    @Override
    public boolean isLiked(Long userId, Long targetId, Integer targetType) {
        QueryWrapper<LikeRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("target_id", targetId)
               .eq("target_type", targetType);
        
        return count(wrapper) > 0;
    }
    
    @Override
    public Long getLikeCount(Long targetId, Integer targetType) {
        QueryWrapper<LikeRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("target_id", targetId)
               .eq("target_type", targetType);
        
        return count(wrapper);
    }
    
    /**
     * 更新目标对象的点赞数
     * @param targetId 目标ID
     * @param targetType 目标类型(1:视频, 2:评论)
     * @param increment 增量(1:增加, -1:减少)
     */
    private void updateLikeCount(Long targetId, Integer targetType, int increment) {
        if (targetType == 1) { // 视频点赞
            // 更新视频点赞数
            Video video = videoService.getById(targetId);
            if (video != null) { // 检查视频是否存在
                video.setLikeCount(video.getLikeCount() + increment);
                videoService.updateById(video);
            }
        } else if (targetType == 2) { // 评论点赞
            // 更新评论点赞数
            if (increment > 0) {
                commentService.incrementLikeCount(targetId);
            } else {
                commentService.decrementLikeCount(targetId);
            }
        }
    }
}