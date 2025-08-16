package com.member.chat.member_chat.chat.service;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.*;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;
import com.member.chat.member_chat.chat.model.entity.Notification;
import com.member.chat.member_chat.chat.repository.ChatRepository;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService{

    private final ChatRepository chatRepository;
    @Override
    public List<Long> checkPrivateChatRoom(String sender, String target) {
        return chatRepository.checkPrivateChatRoom(sender, target);
    }

    @Override
    public Long createChatRoom(ChatMessageDto chatMessage) {
        return chatRepository.createChatRoom(chatMessage);
    }

    @Override
    public List<Long> selectMemberChatRoomsId(Long id) {
        return chatRepository.selectMemberChatRoomsId(id);
    }

    @Override
    public void insertChatLog(ChatMessageDto messageDto) {
        chatRepository.insertChatLog(messageDto);
    }

    @Override
    public List<ChatRoomDto> selectChatRoomList(MemberDto memberDto, CHAT_TYPE chatType) {

        List<ChatRoomDto> rooms = chatRepository.selectChatRoomList(memberDto.getId(), chatType);

        // 채팅방에 참여중인 상대방 info를 조회
        for (ChatRoomDto room : rooms) {
            List<MemberDto> members = chatRepository.selectTargetMemberInfo(room.getRoomId(), String.valueOf(memberDto.getId()));
            room.setMembers(members);
        }

        return rooms;
    }

    @Override
    public List<ChatLogDto> selectChatLog(String roomId, MemberDto memberDto) {
        return chatRepository.selectChatLog(roomId, memberDto);
    }

    @Override
    public void updateReadCntChatLog(MemberDto memberDto, String roomId) {
         chatRepository.updateReadCntChatLog(memberDto, roomId);
    }

    @Override
    public MemberDto selectTargetInfo(String roomId, Long id) {
        return chatRepository.selectTargetInfo(roomId, id);
    }

    @Override
    public List<NewChatListDto> selectNewChatList(MemberDto member) {
        List<MemberDto> newMemberList = chatRepository.selectNewChatList(member.getId());

        List<NewChatListDto> newChatList = new ArrayList<>();
        for (MemberDto memberDto : newMemberList) {
            newChatList.add(NewChatListDto.fromMember(memberDto));
        }
        return newChatList;
    }

    @Override
    public List<ChatRoomDto> createNewChatRoom(MemberDto member, List<String> ids) {

        List<Long> memberIds = new ArrayList<>();
        for (String id : ids) {
            memberIds.add(Long.parseLong(id));
        }
        memberIds.add(member.getId());

        // 채팅방 생성
        chatRepository.createNewChatRoom(memberIds);
        List<ChatRoomDto> rooms = chatRepository.selectChatRoomList(member.getId(), CHAT_TYPE.PRIVATE);

        // 채팅방에 참여중인 상대방 info를 조회
        for (ChatRoomDto room : rooms) {
            List<MemberDto> members = chatRepository.selectTargetMemberInfo(room.getRoomId(), String.valueOf(member.getId()));
            room.setMembers(members);
        }
        return rooms;
    }

    @Override
    public int countNotification(Long id) {
        return chatRepository.countNotification(id);
    }

    @Override
    public List<NotificationDto> SelectNotificationList(MemberDto member) {

        return chatRepository.selectNotificationList(member.getId());
    }

    @Override
    public ChatRoomDto selectChatRoomById(String id) {
        return chatRepository.selectChatRoomById(id);
    }
}
