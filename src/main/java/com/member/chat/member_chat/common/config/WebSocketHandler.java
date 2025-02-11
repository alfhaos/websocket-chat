package com.member.chat.member_chat.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.member.chat.member_chat.chat.command.CommandFactory;
import com.member.chat.member_chat.chat.command.ReceiveChatCommand;
import com.member.chat.member_chat.chat.command.WebSocketCommand;
import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.redis.service.RedisPublisher;
import com.member.chat.member_chat.chat.service.ChatService;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.member.chat.member_chat.util.MyLogger.log;

@Component
@RequiredArgsConstructor
public class WebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionManager clients;
    private static final String DELIMITER = "=";
    private final MemberJpaRepository memberJpaRepository;
    private final ObjectMapper objectMapper;
    private final ChatService chatService;
    private final RedisPublisher redisPublisher;
    private final CommandFactory commandFactory;
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        /*
            TODO 추후 JWT또는 session
             내부에 사용자 정보 담아서 보내는 방식으로 변경 (현재는 url에 쿼리파라미터로 추가했음)
         */
        String[] arr = session.getUri().getQuery().split(DELIMITER);

        Member member = memberJpaRepository.findByNameOrThrow(arr[1]);

        List<Long> chatRooms = chatService.selectMemberChatRoomsId(member.getId());

        // 사용자가 속한 채팅방 목록 구독
        for (Long id : chatRooms) {
            redisPublisher.Subcribe(String.valueOf(id));
        }

        session.getAttributes().put(member.getName(), member);

        // 연결 후 clients에 담는다
        clients.getSessions().put(member.getName(), session);

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        redisPublisher.SubcribeCancel();
        // 연결 종료시 clients에 담는다
        clients.getSessions().remove(session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String id = session.getId();  //메시지를 보낸 아이디
        log("메세지 받음 : "+ message);
        log("세션 : "+ session);
        String payload = message.getPayload();
        ChatMessageDto chatMessage = objectMapper.readValue(payload, ChatMessageDto.class);

        System.out.println("메시지 타입: " + chatMessage.getType());
        System.out.println("보낸 사람: " + chatMessage.getSender());
        System.out.println("받는 사람: " + chatMessage.getTarget());
        System.out.println("내용: " + chatMessage.getMessage());

        WebSocketCommand command = commandFactory.getCommand(COMMAND_CHAT_TYPE.RECEIVE.getValue());
        command.execute(session, chatMessage);

    }
}
