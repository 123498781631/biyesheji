package com.bilibili.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bilibili.entity.Danmu;

import java.util.List;

/**
 * 弹幕服务接口
 */
public interface DanmuService extends IService<Danmu> {
    
    /**
     * 发送弹幕
     * @param danmu 弹幕信息
     * @return 发送结果
     */
    boolean sendDanmu(Danmu danmu);
    
    /**
     * 根据视频ID获取弹幕列表
     * @param videoId 视频ID
     * @param startTime 开始时间（秒）
     * @param endTime 结束时间（秒）
     * @return 弹幕列表
     */
    List<Danmu> getDanmusByVideoId(Long videoId, Float startTime, Float endTime);
    
    /**
     * 审核弹幕
     * @param id 弹幕ID
     * @param status 审核结果（1:通过, 2:屏蔽）
     * @return 审核结果
     */
    boolean auditDanmu(Long id, Integer status);
    
    /**
     * 屏蔽弹幕
     * @param id 弹幕ID
     * @return 屏蔽结果
     */
    boolean blockDanmu(Long id);
    
    /**
     * 根据状态获取弹幕列表
     * @param status 弹幕状态
     * @param page 页码
     * @param size 每页数量
     * @return 弹幕列表
     */
    List<Danmu> getDanmusByStatus(Integer status, int page, int size);
    
    /**
     * 获取待审核弹幕数量
     * @return 待审核弹幕数量
     */
    Long getPendingCount();
}