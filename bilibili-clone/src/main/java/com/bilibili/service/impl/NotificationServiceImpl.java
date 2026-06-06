package com.bilibili.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.Notification;
import com.bilibili.mapper.NotificationMapper;
import com.bilibili.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 消息通知服务实现类
 */
@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {
    
    @Autowired
    private NotificationMapper notificationMapper;
    
    @Override
    public boolean sendNotification(Notification notification) {
        // 设置默认值
        notification.setIsRead(false);
        notification.setCreatedAt(new Date());
        notification.setUpdatedAt(new Date());
        
        // 保存通知
        return save(notification);
    }
    
    @Override
    public List<Notification> getNotificationsByUserId(Long userId, int page, int size) {
        // 构建分页查询
        Page<Notification> notificationPage = new Page<>(page, size);
        
        // 查询指定用户的通知，按创建时间倒序排列
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .orderByDesc("created_at");
        
        // 执行分页查询
        Page<Notification> result = page(notificationPage, wrapper);
        return result.getRecords();
    }
    
    @Override
    public boolean markAsRead(Long id) {
        // 获取通知信息
        Notification notification = getById(id);
        if (notification == null) {
            return false;
        }
        
        // 更新通知状态为已读
        notification.setIsRead(true);
        notification.setUpdatedAt(new Date());
        return updateById(notification);
    }
    
    @Override
    public boolean markAllAsRead(Long userId) {
        // 更新指定用户的所有通知为已读
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("is_read", false);
        
        Notification notification = new Notification();
        notification.setIsRead(true);
        notification.setUpdatedAt(new Date());
        
        return update(notification, wrapper);
    }
    
    @Override
    public Long getUnreadCount(Long userId) {
        // 查询指定用户的未读通知数量
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("is_read", false);
        
        return count(wrapper);
    }
    
    @Override
    public List<Notification> getNotificationsByType(Long userId, Integer type, int page, int size) {
        // 构建分页查询
        Page<Notification> notificationPage = new Page<>(page, size);
        
        // 查询指定用户和类型的通知，按创建时间倒序排列
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("type", type)
               .orderByDesc("created_at");
        
        // 执行分页查询
        Page<Notification> result = page(notificationPage, wrapper);
        return result.getRecords();
    }
}