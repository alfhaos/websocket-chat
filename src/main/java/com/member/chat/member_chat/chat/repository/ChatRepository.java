package com.member.chat.member_chat.chat.repository;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatLogDto;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;
import com.member.chat.member_chat.chat.model.dto.NotificationDto;
import com.member.chat.member_chat.chat.model.entity.Notification;
import com.member.chat.member_chat.member.model.dto.MemberDto;

import java.util.List;

public interface ChatRepository {
    List<Long> checkPrivateChatRoom(String sender, String target);

    Long createChatRoom(ChatMessageDto chatMessage);

    List<Long> selectMemberChatRoomsId(Long id);

    void insertChatLog(ChatMessageDto messageDto);
    List<ChatRoomDto> selectChatRoomList(Long memberId , CHAT_TYPE chatType);
    List<MemberDto> selectTargetMemberInfo(Long roomId, String userId);

    List<ChatLogDto> selectChatLog(String roomId, MemberDto memberDto);

    void updateReadCntChatLog(MemberDto memberDto, String roomId);

    MemberDto selectTargetInfo(String roomId, Long id);

    List<MemberDto> selectNewChatList(Long id);

    void createNewChatRoom(List<Long> memberIds);

    int countNotification(Long id);

    List<NotificationDto> selectNotificationList(Long id);

    ChatRoomDto selectChatRoomById(String id);
}
