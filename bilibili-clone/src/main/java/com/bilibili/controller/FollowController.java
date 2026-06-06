package com.bilibili.controller;

import com.bilibili.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 关注控制器
 */
@RestController
@RequestMapping("/api/follow")
@CrossOrigin
public class FollowController {
    
    @Autowired
    private FollowService followService;
    
    /**
     * 关注用户
     * @param followerId 粉丝ID
     * @param followeeId 被关注者ID
     * @return 关注结果
     */
    @PostMapping("/follow")
    public ResponseEntity<?> follow(@RequestParam Long followerId, @RequestParam Long followeeId) {
        boolean result = followService.follow(followerId, followeeId);
        if (result) {
            return ResponseEntity.ok("关注成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("关注失败");
        }
    }
    
    /**
     * 取消关注
     * @param followerId 粉丝ID
     * @param followeeId 被关注者ID
     * @return 取消关注结果
     */
    @DeleteMapping("/unfollow")
    public ResponseEntity<?> unfollow(@RequestParam Long followerId, @RequestParam Long followeeId) {
        boolean result = followService.unfollow(followerId, followeeId);
        if (result) {
            return ResponseEntity.ok("取消关注成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("取消关注失败");
        }
    }
    
    /**
     * 检查是否已关注
     * @param followerId 粉丝ID
     * @param followeeId 被关注者ID
     * @return 是否已关注
     */
    @GetMapping("/check")
    public ResponseEntity<?> checkFollowing(@RequestParam Long followerId, @RequestParam Long followeeId) {
        boolean isFollowing = followService.isFollowing(followerId, followeeId);
        Map<String, Object> response = new HashMap<>();
        response.put("following", isFollowing);
        return ResponseEntity.ok(response);
    }
}
