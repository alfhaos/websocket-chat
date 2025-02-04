package com.member.chat.member_chat.chat.repository;

import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;

import java.util.List;

public interface ChatRepository {
    List<Long> checkPrivateChatRoom(String sender, String target);

    Long createChatRoom(ChatMessageDto chatMessage);

    List<Long> selectMemberChatRoomsId(Long id);

    void insertChatLog(ChatMessageDto messageDto);
    List<ChatRoomDto> selectChatRoomList(String userName);
}
