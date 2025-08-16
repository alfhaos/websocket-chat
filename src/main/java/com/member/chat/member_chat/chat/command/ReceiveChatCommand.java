package com.member.chat.member_chat.chat.command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.CommonMsgDto;
import com.member.chat.member_chat.chat.model.dto.MessageForSenderDto;
import com.member.chat.member_chat.chat.model.entity.ChatLog;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;
import com.member.chat.member_chat.chat.redis.service.RedisPublisher;
import com.member.chat.member_chat.chat.repository.jpa.ChatLogJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.ChatRoomJpaRepository;
import com.member.chat.member_chat.chat.service.ChatService;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;

import static com.member.chat.member_chat.chat.model.dto.MessageForSenderDto.fromMemssage;

@Component
@RequiredArgsConstructor
public class ReceiveChatCommand implements WebSocketCommand{

    private final ChatService chatService;
    private final RedisPublisher redisPublisher;
    private final ChatLogJpaRepository chatLogJpaRepository;
    private final ChatRoomJpaRepository chatRoomJpaRepository;
    private final MemberJpaRepository memberJpaRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void execute(WebSocketSession session, CommonMsgDto commonMsgDto) throws IOException {

        String jsonData = objectMapper.writeValueAsString(commonMsgDto.getData());
        ChatMessageDto chatMessage = objectMapper.readValue(jsonData, ChatMessageDto.class);
         // 개인간 채팅 일 경우
        if(chatMessage.getType().equals(CHAT_TYPE.PRIVATE.name())) {
            Long chatRoomId = 0L;
            List<Long> result = chatService.checkPrivateChatRoom(chatMessage.getSender(), chatMessage.getTarget());

            // 채팅방이 없을 경우 생성
            if (result.size() < 2) {
                chatRoomId = chatService.createChatRoom(chatMessage);
            } else {
                chatRoomId = chatMessage.getChatRoomId();
            }

            chatMessage.setChatRoomId(chatRoomId);

            // 채팅방에 참여중인 멤버들에게 메세지 전송
             sendMessage(session, chatMessage, commonMsgDto);
        } else {
            // 그룹 채팅일 경우
            sendMessage(session, chatMessage, commonMsgDto);
        }

    }

    private void sendMessage(WebSocketSession session, ChatMessageDto chatMessage, CommonMsgDto commonMsgDto) throws IOException {

        chatMessage.setCommandType(COMMAND_CHAT_TYPE.RECEIVE.getValue());

        ChatRoom chatRoom = chatRoomJpaRepository.findByIdOrThrow(chatMessage.getChatRoomId());
        // 채팅 로그 저장
        ChatLog chatLog = chatLogJpaRepository.save(ChatLog.buildEntity(chatRoom, chatMessage));
        Member member = memberJpaRepository.findByNameOrThrow(chatLog.getCreateUser());
        // redis에 메세지 전송 해서 구독중인 멤버들에게 메세지 전달
        // WebSocketSession ID
        MessageForSenderDto message = fromMemssage(chatLog, member);
        message.setSenderKey(session.getId());

        commonMsgDto.setData(message);
        redisPublisher.publish(new ChannelTopic(String.valueOf(chatMessage.getChatRoomId())), commonMsgDto);

        // 메세지를 보낸 유저에게 응답 메세지 전송(이걸 활용해서 화면에 채팅목록 업데이트)
    }
}
