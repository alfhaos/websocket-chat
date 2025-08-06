package com.member.chat.member_chat.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.member.chat.member_chat.chat.command.CommandFactory;
import com.member.chat.member_chat.chat.command.WebSocketCommand;
import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.CommonMsgDto;
import com.member.chat.member_chat.chat.redis.service.RedisPublisher;
import com.member.chat.member_chat.chat.service.ChatService;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.List;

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
        // 로컬에서 브라우저별 구독 불가..
        for (Long id : chatRooms) {
            redisPublisher.Subcribe(String.valueOf(id));
            clients.addChatRoomSession(String.valueOf(id), session);
        }

        session.getAttributes().put(session.getId(), member);

        // 연결 후 clients에 담는다
        clients.addSession(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 채팅방 구독 취소
        redisPublisher.SubcribeCancel();
        // 연결 종료시 clients에 담는다
        clients.getSessions().remove(session.getId());
        clients.deleteChatRoomSession(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String id = session.getId();  //메시지를 보낸 아이디
        log("메세지 받음 : "+ message);
        log("세션 : "+ session);
        String payload = message.getPayload();
        CommonMsgDto socketMsg = objectMapper.readValue(payload, CommonMsgDto.class);

        System.out.println("메시지 타입: " + socketMsg.getCommandChatType());
        System.out.println("메시지 데이터: " + socketMsg.getData().toString());

        // 메세지 받았을떄 실행
        WebSocketCommand command = commandFactory.getCommand(socketMsg.getCommandChatType().getValue());
        command.execute(session, socketMsg);

    }
}
