package com.member.chat.member_chat.chat.repository;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatLogDto;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;
import com.member.chat.member_chat.chat.model.dto.NotificationDto;
import com.member.chat.member_chat.chat.model.entity.*;
import com.member.chat.member_chat.chat.repository.jpa.ChatLogJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.ChatMemberJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.ChatRoomJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.NotificationJpaRepository;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.member.chat.member_chat.chat.model.dto.ChatLogDto.buildDto;

@Repository
@RequiredArgsConstructor
public class ChatRepositoryImpl implements ChatRepository{

    private final ChatRoomJpaRepository chatRoomJpaRepository;
    private final ChatMemberJpaRepository chatMemberJpaRepository;
    private final MemberJpaRepository memberJpaRepository;
    private final ChatLogJpaRepository chatLogJpaRepository;
    private final NotificationJpaRepository notificationJpaRepository;
    @Override
    public List<Long> checkPrivateChatRoom(String sender, String target) {
        List<String> members = new ArrayList<>();
        members.add(sender);
        members.add(target);
        return chatRoomJpaRepository.checkPrivateChatRoom(members, CHAT_TYPE.PRIVATE);
    }

    @Transactional
    @Override
    public Long createChatRoom(ChatMessageDto chatMessage) {
        String senderName = chatMessage.getSender();
        String targetName = chatMessage.getTarget();
        
        // 채팅방 생성
        ChatRoom chatRoom = new ChatRoom(CHAT_TYPE.PRIVATE);
        chatRoomJpaRepository.save(chatRoom);

        Member sender = memberJpaRepository.findByNameOrThrow(senderName);
        Member target = memberJpaRepository.findByNameOrThrow(targetName);

        ChatMember senderMember = ChatMember.builder()
                .id(new ChatRoomMemberId(sender.getId(), chatRoom.getId()))
                .member(sender)
                .chatRoom(chatRoom)
                .build();
        chatMemberJpaRepository.save(senderMember);

        ChatMember targetMember = ChatMember.builder()
                .id(new ChatRoomMemberId(target.getId(), chatRoom.getId()))
                .member(target)
                .chatRoom(chatRoom)
                .build();
        chatMemberJpaRepository.save(targetMember);

        return chatRoom.getId();
    }

    @Override
    public List<Long> selectMemberChatRoomsId(Long id) {
        return chatMemberJpaRepository.selectMemberChatRoomsId(id);
    }
    @Transactional
    @Override
    public void insertChatLog(ChatMessageDto messageDto) {
        ChatRoom chatRoom = chatRoomJpaRepository.findByIdOrThrow(messageDto.getChatRoomId());

        ChatLog chatLog = ChatLog.buildEntity(chatRoom, messageDto);
        chatLogJpaRepository.save(chatLog);
    }

    @Override
    public List<ChatRoomDto> selectChatRoomList(Long memberId, CHAT_TYPE chatType) {
        return chatRoomJpaRepository.selectChatRoomListByUserName(memberId, chatType.name());
    }

    @Override
    public List<MemberDto> selectTargetMemberInfo(Long roomId, String userId) {
        return chatRoomJpaRepository.selectTargetMemberInfo(roomId,Long.parseLong(userId));
    }

    @Override
    public List<ChatLogDto> selectChatLog(String roomId, MemberDto memberDto) {
        List<Map<String, Object>> list = chatLogJpaRepository.selectChatLog(Long.parseLong(roomId), memberDto.getName());
        List<ChatLogDto> result = new ArrayList<>();
        for (Map<String, Object> map : list) {
            MemberDto sender = new MemberDto((Long) map.get("memberId"), (String) map.get("name"),(String) map.get("profile"));
            ChatLogDto chatLogDto = buildDto(map, sender);
            result.add(chatLogDto);
        }

        return result;
    }

    @Transactional
    @Override
    public void updateReadCntChatLog(MemberDto memberDto, String roomId) {
        int result = chatLogJpaRepository.updateReadCntChatLog(memberDto.getName(), Long.parseLong(roomId));
    }

    @Override
    public MemberDto selectTargetInfo(String roomId, Long id) {
        return chatMemberJpaRepository.selectTargetInfo(Long.parseLong(roomId), id);
    }

    @Override
    public List<MemberDto> selectNewChatList(Long id) {
        return chatRoomJpaRepository.selectNewChatList(id);
    }

    @Override
    public void createNewChatRoom(List<Long> memberIds) {

        // 채팅방 생성
        ChatRoom chatRoom = null;

        // 참여 멤버가 2명 초과일 경우 그룹방 | 2명 이하 일경우 개인 채팅방
        if(memberIds.size() > 2) {
            chatRoom = new ChatRoom(CHAT_TYPE.GROUP);
        }else {
            chatRoom = new ChatRoom(CHAT_TYPE.PRIVATE);
        }
        chatRoomJpaRepository.save(chatRoom);

        for (Long memberId : memberIds) {
            Member member = memberJpaRepository.findByIdOrThrow(memberId);
            ChatMember chatMember = ChatMember.builder()
                .id(new ChatRoomMemberId(member.getId(), chatRoom.getId()))
                .member(member)
                .chatRoom(chatRoom)
                .build();
            chatMemberJpaRepository.save(chatMember);

        }
    }

    @Override
    public int countNotification(Long id) {
        return notificationJpaRepository.countTargetNotification(id);
    }

    @Override
    public List<NotificationDto> selectNotificationList(Long id) {
        return notificationJpaRepository.selectNotificationList(id);
    }

    @Override
    public ChatRoomDto selectChatRoomById(String id) {
        return ChatRoomDto.fromEntity(chatRoomJpaRepository.findByIdOrThrow(Long.parseLong(id)));
    }
}
