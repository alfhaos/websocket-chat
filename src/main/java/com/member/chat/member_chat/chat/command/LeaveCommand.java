package com.member.chat.member_chat.chat.command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;
import com.member.chat.member_chat.chat.model.dto.CommonMsgDto;
import com.member.chat.member_chat.chat.model.dto.MessageForSenderDto;
import com.member.chat.member_chat.chat.model.entity.ChatLog;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;
import com.member.chat.member_chat.chat.redis.service.RedisPublisher;
import com.member.chat.member_chat.chat.repository.jpa.ChatLogJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.ChatRoomJpaRepository;
import com.member.chat.member_chat.chat.service.ChatService;
import com.member.chat.member_chat.common.config.WebSocketSessionManager;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;

import static com.member.chat.member_chat.chat.model.dto.MessageForSenderDto.fromMemssage;

@Component
@RequiredArgsConstructor
public class LeaveCommand implements WebSocketCommand{
    private final ObjectMapper objectMapper;
    private final WebSocketSessionManager socketSessionManager;
    @Override
    public void execute(WebSocketSession session, CommonMsgDto commonMsgDto) throws IOException {

        String chatRoomId = objectMapper.writeValueAsString(commonMsgDto.getData());
        
        // 채팅방 세션에서 해당 세션 삭제
        socketSessionManager.deleteChatRoomSession(chatRoomId,session);
    }
}
