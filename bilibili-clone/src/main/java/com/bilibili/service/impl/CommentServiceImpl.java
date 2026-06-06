package com.bilibili.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.Comment;
import com.bilibili.entity.Video;
import com.bilibili.mapper.CommentMapper;
import com.bilibili.service.CommentService;
import com.bilibili.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评论服务实现类
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private VideoService videoService;
    
    @Override
    public boolean addComment(Comment comment) {
        // 设置默认值
        comment.setLikeCount(0L);
        comment.setStatus(1); // 正常状态
        
        // 保存评论信息
        boolean result = save(comment);
        if (result) {
            // 更新视频的评论数
            updateVideoCommentCount(comment.getVideoId());
        }
        return result;
    }
    
    @Override
    public List<Comment> getCommentsByVideoId(Long videoId, int page, int size) {
        // 构建分页查询
        Page<Comment> commentPage = new Page<>(page, size);
        
        // 查询视频的一级评论，按创建时间倒序排列
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("video_id", videoId)
               .isNull("parent_id") // 一级评论
               .eq("status", 1) // 正常状态
               .orderByDesc("created_at");
        
        // 执行分页查询
        Page<Comment> result = page(commentPage, wrapper);
        return result.getRecords();
    }
    
    @Override
    public List<Comment> getRepliesByParentId(Long parentId, int page, int size) {
        // 构建分页查询
        Page<Comment> commentPage = new Page<>(page, size);
        
        // 查询指定父评论的回复，按创建时间正序排列
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", parentId)
               .eq("status", 1) // 正常状态
               .orderByAsc("created_at");
        
        // 执行分页查询
        Page<Comment> result = page(commentPage, wrapper);
        return result.getRecords();
    }
    
    @Override
    public boolean deleteComment(Long commentId) {
        // 获取要删除的评论，以便后续更新视频评论数
        Comment comment = getById(commentId);
        if (comment == null) {
            return false;
        }
        
        // 删除评论（软删除可以考虑，这里直接物理删除）
        boolean result = removeById(commentId);
        if (result) {
            // 删除该评论的所有回复
            QueryWrapper<Comment> replyWrapper = new QueryWrapper<>();
            replyWrapper.eq("parent_id", commentId);
            remove(replyWrapper);
            
            // 更新视频的评论数
            updateVideoCommentCount(comment.getVideoId());
        }
        return result;
    }
    
    @Override
    public Long incrementLikeCount(Long commentId) {
        // 查询当前评论
        Comment currentComment = getById(commentId);
        if (currentComment == null) {
            return 0L;
        }
        
        // 更新点赞数
        currentComment.setLikeCount(currentComment.getLikeCount() + 1);
        boolean result = updateById(currentComment);
        
        // 返回更新后的点赞数
        return currentComment.getLikeCount();
    }
    
    @Override
    public Long decrementLikeCount(Long commentId) {
        // 查询当前评论
        Comment currentComment = getById(commentId);
        if (currentComment == null) {
            return 0L;
        }
        
        // 更新点赞数
        currentComment.setLikeCount(Math.max(0, currentComment.getLikeCount() - 1));
        boolean result = updateById(currentComment);
        
        // 返回更新后的点赞数
        return currentComment.getLikeCount();
    }
    
    /**
     * 更新视频的评论数
     * @param videoId 视频ID
     */
    private void updateVideoCommentCount(Long videoId) {
        // 查询该视频的所有评论数量（包括顶级评论和回复）
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("video_id", videoId)
               .eq("status", 1); // 只统计正常状态的评论
        
        Long commentCount = count(wrapper);
        
        // 更新视频的评论数
        Video video = videoService.getById(videoId);
        if (video != null) {
            video.setCommentCount(commentCount);
            videoService.updateById(video);
        }
    }
}