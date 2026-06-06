package com.bilibili.producer;

import com.bilibili.entity.VideoTranscodeMessage;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

/**
 * 视频转码消息生产者
 */
@Component
@ConditionalOnProperty(name = "rocketmq.name-server", havingValue = "localhost:9876")
public class VideoTranscodeProducer {
    
    @Autowired(required = false)
    private RocketMQTemplate rocketMQTemplate;
    
    /**
     * 发送视频转码消息
     * @param message 转码消息
     */
    public void sendTranscodeMessage(VideoTranscodeMessage message) {
        if (rocketMQTemplate != null) {
            // 发送同步消息到视频转码主题
            rocketMQTemplate.send("video_transcode_topic", 
                    MessageBuilder.withPayload(message).build());
        }
    }
}