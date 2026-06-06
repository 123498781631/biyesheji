package com.bilibili.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilibili.entity.Notification;

import java.util.List;

/**
 * 消息通知服务接口
 */
public interface NotificationService extends IService<Notification> {
    
    /**
     * 发送通知
     * @param notification 通知信息
     * @return 发送结果
     */
    boolean sendNotification(Notification notification);
    
    /**
     * 根据用户ID获取通知列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 通知列表
     */
    List<Notification> getNotificationsByUserId(Long userId, int page, int size);
    
    /**
     * 标记通知为已读
     * @param id 通知ID
     * @return 标记结果
     */
    boolean markAsRead(Long id);
    
    /**
     * 标记所有通知为已读
     * @param userId 用户ID
     * @return 标记结果
     */
    boolean markAllAsRead(Long userId);
    
    /**
     * 获取未读通知数量
     * @param userId 用户ID
     * @return 未读通知数量
     */
    Long getUnreadCount(Long userId);
    
    /**
     * 根据类型获取通知列表
     * @param userId 用户ID
     * @param type 通知类型
     * @param page 页码
     * @param size 每页数量
     * @return 通知列表
     */
    List<Notification> getNotificationsByType(Long userId, Integer type, int page, int size);
}