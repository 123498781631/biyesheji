package com.bilibili.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilibili.entity.Comment;

import java.util.List;

/**
 * 评论服务接口
 */
public interface CommentService extends IService<Comment> {
    
    /**
     * 添加评论
     * @param comment 评论信息
     * @return 添加结果
     */
    boolean addComment(Comment comment);
    
    /**
     * 获取视频的评论列表
     * @param videoId 视频ID
     * @param page 页码
     * @param size 每页数量
     * @return 评论列表
     */
    List<Comment> getCommentsByVideoId(Long videoId, int page, int size);
    
    /**
     * 获取评论的回复列表
     * @param parentId 父评论ID
     * @param page 页码
     * @param size 每页数量
     * @return 回复列表
     */
    List<Comment> getRepliesByParentId(Long parentId, int page, int size);
    
    /**
     * 删除评论
     * @param commentId 评论ID
     * @return 删除结果
     */
    boolean deleteComment(Long commentId);
    
    /**
     * 增加评论点赞数
     * @param commentId 评论ID
     * @return 增加后的点赞数
     */
    Long incrementLikeCount(Long commentId);
    
    /**
     * 减少评论点赞数
     * @param commentId 评论ID
     * @return 减少后的点赞数
     */
    Long decrementLikeCount(Long commentId);
}