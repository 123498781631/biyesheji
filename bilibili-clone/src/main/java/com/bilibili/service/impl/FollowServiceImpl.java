package com.bilibili.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.Follow;
import com.bilibili.mapper.FollowMapper;
import com.bilibili.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 关注服务实现类
 */
@Service
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements FollowService {
    
    @Autowired
    private FollowMapper followMapper;
    
    @Transactional
    @Override
    public boolean follow(Long followerId, Long followeeId) {
        // 检查是否已关注
        if (isFollowing(followerId, followeeId)) {
            return false;
        }
        
        // 创建关注记录
        Follow follow = new Follow();
        follow.setFollowerId(followerId);
        follow.setFolloweeId(followeeId);
        
        // 保存关注记录
        return save(follow);
    }
    
    @Transactional
    @Override
    public boolean unfollow(Long followerId, Long followeeId) {
        // 检查是否已关注
        if (!isFollowing(followerId, followeeId)) {
            return false;
        }
        
        // 删除关注记录
        QueryWrapper<Follow> wrapper = new QueryWrapper<>();
        wrapper.eq("follower_id", followerId)
               .eq("followee_id", followeeId);
        
        return remove(wrapper);
    }
    
    @Override
    public boolean isFollowing(Long followerId, Long followeeId) {
        QueryWrapper<Follow> wrapper = new QueryWrapper<>();
        wrapper.eq("follower_id", followerId)
               .eq("followee_id", followeeId);
        
        return count(wrapper) > 0;
    }
    
    @Override
    public List<Long> getFollowingList(Long userId, int page, int size) {
        // 构建分页查询
        Page<Follow> followPage = new Page<>(page, size);
        
        // 查询用户关注的人，按创建时间倒序排列
        QueryWrapper<Follow> wrapper = new QueryWrapper<>();
        wrapper.eq("follower_id", userId)
               .orderByDesc("created_at");
        
        // 执行分页查询
        Page<Follow> result = page(followPage, wrapper);
        
        // 提取关注的人ID列表
        return result.getRecords().stream()
                .map(Follow::getFolloweeId)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Long> getFollowerList(Long userId, int page, int size) {
        // 构建分页查询
        Page<Follow> followPage = new Page<>(page, size);
        
        // 查询用户的粉丝，按创建时间倒序排列
        QueryWrapper<Follow> wrapper = new QueryWrapper<>();
        wrapper.eq("followee_id", userId)
               .orderByDesc("created_at");
        
        // 执行分页查询
        Page<Follow> result = page(followPage, wrapper);
        
        // 提取粉丝ID列表
        return result.getRecords().stream()
                .map(Follow::getFollowerId)
                .collect(Collectors.toList());
    }
}