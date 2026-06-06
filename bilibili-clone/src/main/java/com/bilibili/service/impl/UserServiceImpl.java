package com.bilibili.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.User;
import com.bilibili.mapper.UserMapper;
import com.bilibili.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (getByUsername(user.getUsername()) != null) {
            return false;
        }
        
        // 检查邮箱是否已存在
        if (getByEmail(user.getEmail()) != null) {
            return false;
        }
        
        // 设置默认值
        user.setStatus(1); // 正常状态
        user.setRole(0); // 普通用户
        
        // 保存用户信息
        return save(user);
    }
    
    @Override
    public User login(String username, String password) {
        // 根据用户名获取用户信息
        User user = getByUsername(username);
        
        // 如果用户不存在，尝试根据邮箱获取
        if (user == null) {
            user = getByEmail(username);
        }
        
        // 验证密码
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        
        return null;
    }
    
    @Override
    public User getByUsername(String username) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return userMapper.selectOne(wrapper);
    }
    
    @Override
    public User getByEmail(String email) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("email", email);
        return userMapper.selectOne(wrapper);
    }
}