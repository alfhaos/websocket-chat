package com.member.chat.member_chat.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.MessageForSenderDto;
import com.member.chat.member_chat.common.config.WebSocketSessionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.member.chat.member_chat.chat.model.dto.MessageForSenderDto.fromMemssage;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisMessageSubscriber implements MessageListener {
    private final ObjectMapper objectMapper;
    private final WebSocketSessionManager sessionManager;
    @Override
    public void onMessage(Message message, byte[] pattern) {
        // Redis에서 수신한 메시지를 ChatMessageDto로 변환
        //{"id":null,"type":"PRIVATE","sender":"sender","target":"target","message":"안녕 영화보자","chatRoomId":1,"commandType":"RECEIVE"}

        try {
            String messageBody = new String(message.getBody());
            MessageForSenderDto chatMessage = objectMapper.readValue(messageBody, MessageForSenderDto.class);

            String roomId = String.valueOf(chatMessage.getChatRoomId());

            List<WebSocketSession> chatRoomSessions = sessionManager.getChatRoomSessions().get(roomId);


            for (WebSocketSession session : chatRoomSessions) {
                if(session.getId().equals(chatMessage.getSenderKey())) {
                    // 발신자
                    chatMessage.setMyMessage(true);
                    chatMessage.setShowAvatar(false);
                } else {
                    // 수신자
                    chatMessage.setMyMessage(false);
                    chatMessage.setShowAvatar(true);
                }
                if(session.isOpen()) {
                    session.sendMessage(new TextMessage(
                            objectMapper.writeValueAsString(chatMessage)));
                }
            }

        } catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
