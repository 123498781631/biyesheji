package com.bilibili.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilibili.entity.Follow;

import java.util.List;

/**
 * 关注服务接口
 */
public interface FollowService extends IService<Follow> {
    
    /**
     * 关注用户
     * @param followerId 粉丝ID
     * @param followeeId 被关注者ID
     * @return 关注结果
     */
    boolean follow(Long followerId, Long followeeId);
    
    /**
     * 取消关注
     * @param followerId 粉丝ID
     * @param followeeId 被关注者ID
     * @return 取消关注结果
     */
    boolean unfollow(Long followerId, Long followeeId);
    
    /**
     * 检查是否已关注
     * @param followerId 粉丝ID
     * @param followeeId 被关注者ID
     * @return 是否已关注
     */
    boolean isFollowing(Long followerId, Long followeeId);
    
    /**
     * 获取用户关注的人列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 关注的人列表
     */
    List<Long> getFollowingList(Long userId, int page, int size);
    
    /**
     * 获取用户的粉丝列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 粉丝列表
     */
    List<Long> getFollowerList(Long userId, int page, int size);
}