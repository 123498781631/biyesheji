package com.bilibili.controller;

import com.bilibili.entity.Notification;
import com.bilibili.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息通知控制器
 */
@RestController
@RequestMapping("/api/notification")
@CrossOrigin
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * 获取用户通知列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 通知列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getNotificationsByUserId(@PathVariable Long userId, 
                                                  @RequestParam(defaultValue = "1") int page, 
                                                  @RequestParam(defaultValue = "10") int size) {
        List<Notification> notifications = notificationService.getNotificationsByUserId(userId, page, size);
        return ResponseEntity.ok(notifications);
    }
    
    /**
     * 根据类型获取通知列表
     * @param userId 用户ID
     * @param type 通知类型
     * @param page 页码
     * @param size 每页数量
     * @return 通知列表
     */
    @GetMapping("/user/{userId}/type/{type}")
    public ResponseEntity<?> getNotificationsByType(@PathVariable Long userId, 
                                                 @PathVariable Integer type, 
                                                 @RequestParam(defaultValue = "1") int page, 
                                                 @RequestParam(defaultValue = "10") int size) {
        List<Notification> notifications = notificationService.getNotificationsByType(userId, type, page, size);
        return ResponseEntity.ok(notifications);
    }
    
    /**
     * 标记通知为已读
     * @param id 通知ID
     * @return 标记结果
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long id) {
        boolean result = notificationService.markAsRead(id);
        if (result) {
            return ResponseEntity.ok("标记已读成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("标记已读失败");
        }
    }
    
    /**
     * 标记所有通知为已读
     * @param userId 用户ID
     * @return 标记结果
     */
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<?> markAllAsRead(@PathVariable Long userId) {
        boolean result = notificationService.markAllAsRead(userId);
        if (result) {
            return ResponseEntity.ok("标记全部已读成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("标记全部已读失败");
        }
    }
    
    /**
     * 获取未读通知数量
     * @param userId 用户ID
     * @return 未读通知数量
     */
    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<?> getUnreadCount(@PathVariable Long userId) {
        Long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(count);
    }
    
    /**
     * 发送测试通知
     * @param notification 通知信息
     * @return 发送结果
     */
    @PostMapping("/send")
    public ResponseEntity<?> sendNotification(@RequestBody Notification notification) {
        boolean result = notificationService.sendNotification(notification);
        if (result) {
            return ResponseEntity.ok("发送通知成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("发送通知失败");
        }
    }
}