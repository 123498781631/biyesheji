package com.bilibili.consumer;

import com.bilibili.entity.Video;
import com.bilibili.entity.VideoTranscodeMessage;
import com.bilibili.service.VideoService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 视频转码消息消费者
 * 暂时注释掉，避免测试环境中RocketMQ连接失败
 */
//@Component
//@RocketMQMessageListener(topic = "video_transcode_topic", consumerGroup = "video_transcode_group")
public class VideoTranscodeConsumer implements RocketMQListener<VideoTranscodeMessage> {
    
    @Autowired
    private VideoService videoService;
    
    @Override
    public void onMessage(VideoTranscodeMessage message) {
        try {
            System.out.println("开始处理视频转码请求：" + message.getVideoId());
            
            // 模拟视频转码过程（实际项目中这里会调用转码服务）
            TimeUnit.SECONDS.sleep(5);
            
            // 转码完成后更新视频状态为审核通过
            Video video = videoService.getById(message.getVideoId());
            if (video != null) {
                video.setStatus(1); // 审核通过
                videoService.updateById(video);
                System.out.println("视频转码完成，视频ID：" + message.getVideoId() + "，状态已更新为审核通过");
            }
        } catch (Exception e) {
            System.err.println("视频转码失败：" + message.getVideoId());
            e.printStackTrace();
        }
    }
}