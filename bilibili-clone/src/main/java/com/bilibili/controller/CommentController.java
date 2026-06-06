package com.bilibili.controller;

import com.bilibili.entity.Comment;
import com.bilibili.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论控制器
 */
@CrossOrigin
@RestController
@RequestMapping("/api/comment")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    /**
     * 添加评论
     * @param comment 评论信息
     * @return 添加结果
     */
    @PostMapping
    public ResponseEntity<Boolean> addComment(@RequestBody Comment comment) {
        boolean result = commentService.addComment(comment);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取视频的评论列表
     * @param videoId 视频ID
     * @param page 页码
     * @param size 每页数量
     * @return 评论列表
     */
    @GetMapping("/video/{videoId}")
    public ResponseEntity<List<Comment>> getCommentsByVideoId(
            @PathVariable Long videoId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<Comment> comments = commentService.getCommentsByVideoId(videoId, page, size);
        return ResponseEntity.ok(comments);
    }
    
    /**
     * 获取评论的回复列表
     * @param parentId 父评论ID
     * @param page 页码
     * @param size 每页数量
     * @return 回复列表
     */
    @GetMapping("/reply/{parentId}")
    public ResponseEntity<List<Comment>> getRepliesByParentId(
            @PathVariable Long parentId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<Comment> replies = commentService.getRepliesByParentId(parentId, page, size);
        return ResponseEntity.ok(replies);
    }
    
    /**
     * 删除评论
     * @param commentId 评论ID
     * @return 删除结果
     */
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Boolean> deleteComment(@PathVariable Long commentId) {
        boolean result = commentService.deleteComment(commentId);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 增加评论点赞数
     * @param commentId 评论ID
     * @return 增加后的点赞数
     */
    @PutMapping("/{commentId}/like/increment")
    public ResponseEntity<Long> incrementLikeCount(@PathVariable Long commentId) {
        Long likeCount = commentService.incrementLikeCount(commentId);
        return ResponseEntity.ok(likeCount);
    }
    
    /**
     * 减少评论点赞数
     * @param commentId 评论ID
     * @return 减少后的点赞数
     */
    @PutMapping("/{commentId}/like/decrement")
    public ResponseEntity<Long> decrementLikeCount(@PathVariable Long commentId) {
        Long likeCount = commentService.decrementLikeCount(commentId);
        return ResponseEntity.ok(likeCount);
    }
}
