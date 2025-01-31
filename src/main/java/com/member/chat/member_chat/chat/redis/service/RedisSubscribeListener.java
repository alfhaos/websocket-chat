package com.member.chat.member_chat.chat.redis.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.repository.jpa.ChatLogJpaRepository;
import com.member.chat.member_chat.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import static com.member.chat.member_chat.util.MyLogger.log;

@Service
@RequiredArgsConstructor
public class RedisSubscribeListener implements MessageListener {

    private final RedisTemplate<String, Object> template;
    private final ObjectMapper objectMapper;
    private final ChatService chatService;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try{
            String publishMessage = template
                    .getStringSerializer().deserialize(message.getBody());

            ChatMessageDto messageDto = objectMapper.readValue(publishMessage, ChatMessageDto.class);

            log("Redis Subscribe Channel : " + message);
            log("Redis SUB Message : " + messageDto.getMessage());

            chatService.insertChatLog(messageDto);
        } catch (Exception e) {
            log(e);
        }
    }
}
