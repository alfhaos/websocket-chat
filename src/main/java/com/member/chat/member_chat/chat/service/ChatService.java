package com.member.chat.member_chat.chat.service;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.*;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;
import com.member.chat.member_chat.member.model.dto.MemberDto;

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
    List<ChatRoomDto> selectChatRoomList(MemberDto mebmerDto, CHAT_TYPE chatType);

    // 채팅 내역 조회
    List<ChatLogDto> selectChatLog(String roomId, MemberDto memberDto);

    // 채팅 읽음 처리
    void updateReadCntChatLog(MemberDto memberDto, String roomId);

    // 채팅 참여중인 타겟 정보
    MemberDto selectTargetInfo(String roomId, Long id);

    // 새로운 채팅방 목록 조회
    List<NewChatListDto> selectNewChatList(MemberDto member);

    // 새로운 채팅방 생성
    List<ChatRoomDto> createNewChatRoom(MemberDto member, List<String> ids);
    
    // 알림 여부 확인
    int countNotification(Long id);

    // 알림 목록 조회
    List<NotificationDto> SelectNotificationList(MemberDto member);

    // 채팅방 정보 조회
    ChatRoomDto selectChatRoomById(String id);
}
