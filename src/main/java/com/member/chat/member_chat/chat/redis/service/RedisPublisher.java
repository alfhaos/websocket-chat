package com.member.chat.member_chat.chat.redis.service;

import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.CommonMsgDto;
import com.member.chat.member_chat.chat.model.dto.MessageForSenderDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisPublisher {

    private final RedisTemplate<String, Object> template;
    private final RedisMessageListenerContainer redisMessageListenerContainer;
     // 각 Channel 별 Listener
    private final RedisSubscribeListener redisSubscribeListener;

    // 채널 구독(채팅방 구독)
    public void Subcribe(String channel) {
        redisMessageListenerContainer.addMessageListener(redisSubscribeListener, new ChannelTopic(channel));
    }

    public void publish(ChannelTopic topic, CommonMsgDto dto) {
        template.convertAndSend(topic.getTopic(), dto);
    }

    public void SubcribeCancel() {
        redisMessageListenerContainer.removeMessageListener(redisSubscribeListener);
    }
}
