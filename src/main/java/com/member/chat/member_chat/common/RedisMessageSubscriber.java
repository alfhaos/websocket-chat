package com.member.chat.member_chat.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;
import com.member.chat.member_chat.chat.model.dto.CommonMsgDto;
import com.member.chat.member_chat.chat.model.dto.MessageForSenderDto;
import com.member.chat.member_chat.chat.model.entity.Notification;
import com.member.chat.member_chat.chat.repository.jpa.ChatRoomJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.NotificationJpaRepository;
import com.member.chat.member_chat.common.config.WebSocketSessionManager;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisMessageSubscriber implements MessageListener {
    private final ObjectMapper objectMapper;
    private final WebSocketSessionManager sessionManager;
    private final MemberJpaRepository memberJpaRepository;
    private final NotificationJpaRepository notificationJpaRepository;
    private final ChatRoomJpaRepository chatRoomJpaRepository;
    @Override
    public void onMessage(Message message, byte[] pattern) {
        // Redis에서 수신한 메시지를 ChatMessageDto로 변환
        //{"id":null,"type":"PRIVATE","sender":"sender","target":"target","message":"안녕 영화보자","chatRoomId":1,"commandType":"RECEIVE"}

        try {
            String messageBody = new String(message.getBody());
            CommonMsgDto commonMsgDto = objectMapper.readValue(messageBody, CommonMsgDto.class);


            // 채팅 메세지 수신일 경우
            if(commonMsgDto.getCommandChatType().equals(COMMAND_CHAT_TYPE.RECEIVE)) {

                MessageForSenderDto chatMessage = objectMapper.convertValue(commonMsgDto.getData(), MessageForSenderDto.class);
                String roomId = String.valueOf(chatMessage.getChatRoomId());
                ChatRoomDto chatRoomDto = ChatRoomDto.fromEntity(chatRoomJpaRepository.findByIdOrThrow(Long.parseLong(roomId)));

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

                        // 개인 채팅의 경우 상대방이 세션에 들어와 있으면 해당 메세지의 읽음 카운트를 0으로 설정
                        if(chatRoomDto.getChatType().equals(CHAT_TYPE.PRIVATE) && chatRoomSessions.size() >= 2) {
                            chatMessage.setReadCnt(0);
                        } else if(chatRoomDto.getChatType().equals(CHAT_TYPE.PRIVATE)) {
                            chatMessage.setReadCnt(1);
                        }

                        // 단체 채팅일 경우 읽음 카운트 설정 x
                        if(chatRoomDto.getChatType().equals(CHAT_TYPE.GROUP)){
                            chatMessage.setReadCnt(0);
                        }

                        commonMsgDto.setData(chatMessage);
                        session.sendMessage(new TextMessage(
                                objectMapper.writeValueAsString(commonMsgDto)));
                    }
                }

                // 개인간의 채팅일 경우 상대방이 세션에 들어와 있으면 알림을 따로 보내지 않음
                if(chatRoomSessions.size() < 2) {
                    // 상대방이 세션에 없을 겅우 알림 저장
                    Member targetMember = memberJpaRepository.findPrivateChatRoomMember(Long.parseLong(roomId), Long.parseLong(chatMessage.getSender().getId()));
                    Notification notification = notificationJpaRepository.findByMemberAndTargetId(targetMember, Long.parseLong(roomId));
                    if(notification == null) {
                        // 알림이 없을 경우 새로 생성
                        notification = Notification.createNotification(targetMember, Long.parseLong(roomId), chatMessage.getSender().getId());
                    } else {
                        // 알림이 있을 경우 기존 알림의 생성 날짜만 업데이트
                        notification.updateDate();
                    }
                    notificationJpaRepository.save(notification);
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
