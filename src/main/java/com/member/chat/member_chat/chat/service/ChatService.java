package com.member.chat.member_chat.chat.service;

import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;

import java.util.List;

public interface ChatService {

    // 채팅방 생성 여부 확인
    List<Long> checkPrivateChatRoom(String sender, String target);

    // 채팅방 생성
    Long createChatRoom(ChatMessageDto chatMessage);

    // 사용자가 속한 채팅방 목록
    List<Long> selectMemberChatRoomsId(Long id);

    // 채팅내역 저장
    void insertChatLog(ChatMessageDto messageDto);

    // 채팅방 목록 조회
    List<ChatRoomDto> selectChatRoomList(String userId);
}
