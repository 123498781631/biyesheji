package com.bilibili.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bilibili.entity.Danmu;
import com.bilibili.mapper.DanmuMapper;
import com.bilibili.service.DanmuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 弹幕服务实现类
 */
@Service
public class DanmuServiceImpl extends ServiceImpl<DanmuMapper, Danmu> implements DanmuService {
    
    @Autowired
    private DanmuMapper danmuMapper;
    
    @Override
    public boolean sendDanmu(Danmu danmu) {
        // 设置默认值
        danmu.setColor(danmu.getColor() != null ? danmu.getColor() : "#ffffff");
        danmu.setType(danmu.getType() != null ? danmu.getType() : 0);
        danmu.setStatus(1); // 默认直接通过审核
        danmu.setCreatedAt(new Date());
        danmu.setUpdatedAt(new Date());
        
        // 保存弹幕
        return save(danmu);
    }
    
    @Override
    public List<Danmu> getDanmusByVideoId(Long videoId, Float startTime, Float endTime) {
        // 查询指定视频在指定时间范围内的正常弹幕，按时间顺序排列
        QueryWrapper<Danmu> wrapper = new QueryWrapper<>();
        wrapper.eq("video_id", videoId)
               .eq("status", 1); // 正常状态
        
        // 添加时间范围条件
        if (startTime != null) {
            wrapper.ge("time", startTime);
        }
        if (endTime != null) {
            wrapper.le("time", endTime);
        }
        
        // 按时间顺序排列
        wrapper.orderByAsc("time");
        
        // 执行查询
        return list(wrapper);
    }
    
    @Override
    public boolean auditDanmu(Long id, Integer status) {
        // 获取弹幕信息
        Danmu danmu = getById(id);
        if (danmu == null) {
            return false;
        }
        
        // 更新弹幕状态
        danmu.setStatus(status);
        danmu.setUpdatedAt(new Date());
        return updateById(danmu);
    }
    
    @Override
    public boolean blockDanmu(Long id) {
        // 屏蔽弹幕，即设置状态为2
        return auditDanmu(id, 2);
    }
    
    @Override
    public List<Danmu> getDanmusByStatus(Integer status, int page, int size) {
        // 构建分页查询
        Page<Danmu> danmuPage = new Page<>(page, size);
        
        // 查询指定状态的弹幕，按创建时间倒序排列
        QueryWrapper<Danmu> wrapper = new QueryWrapper<>();
        wrapper.eq("status", status)
               .orderByDesc("created_at");
        
        // 执行分页查询
        Page<Danmu> result = page(danmuPage, wrapper);
        return result.getRecords();
    }
    
    @Override
    public Long getPendingCount() {
        // 查询待审核弹幕数量
        QueryWrapper<Danmu> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 0); // 待审核状态
        
        return count(wrapper);
    }
}