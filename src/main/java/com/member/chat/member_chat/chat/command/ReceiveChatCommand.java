package com.member.chat.member_chat.chat.command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.redis.service.RedisPublisher;
import com.member.chat.member_chat.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
@Component
@RequiredArgsConstructor
public class ReceiveChatCommand implements WebSocketCommand{

    private final ChatService chatService;
    private final RedisPublisher redisPublisher;

    @Override
    public void execute(WebSocketSession session,ChatMessageDto chatMessage) throws IOException {


         // 개인간 채팅 일 경우
        if(chatMessage.getType().equals(CHAT_TYPE.PRIVATE.name())) {
            Long chatRoomId = 0L;
            List<Long> result = chatService.checkPrivateChatRoom(chatMessage.getSender(), chatMessage.getTarget());

            // 채팅방이 없을 경우 생성
            if (result.size() < 2) {
                chatRoomId = chatService.createChatRoom(chatMessage);
            } else {
                chatRoomId = result.get(0);
            }

            chatMessage.setChatRoomId(chatRoomId);
            chatMessage.setCommandType(COMMAND_CHAT_TYPE.RECEIVE.getValue());
            // redis에 메세지 전송
            redisPublisher.publish(new ChannelTopic(String.valueOf(chatMessage.getChatRoomId())), chatMessage);

            ObjectMapper mapper = new ObjectMapper();
            String response = mapper.writeValueAsString(chatMessage);
            session.sendMessage(new TextMessage(response));
        }

    }
}
