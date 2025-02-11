package com.member.chat.member_chat.chat.repository;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatLogDto;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;
import com.member.chat.member_chat.chat.model.entity.ChatLog;
import com.member.chat.member_chat.chat.model.entity.ChatMember;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;
import com.member.chat.member_chat.chat.model.entity.ChatRoomMemberId;
import com.member.chat.member_chat.chat.repository.jpa.ChatLogJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.ChatMemberJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.ChatRoomJpaRepository;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ChatRepositoryImpl implements ChatRepository{

    private final ChatRoomJpaRepository chatRoomJpaRepository;
    private final ChatMemberJpaRepository chatMemberJpaRepository;
    private final MemberJpaRepository memberJpaRepository;
    private final ChatLogJpaRepository chatLogJpaRepository;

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
    public List<ChatRoomDto> selectChatRoomList(Long memberId) {
        return chatRoomJpaRepository.selectChatRoomListByUserName(memberId);
    }

    @Override
    public List<MemberDto> selectTargetMemberInfo(Long roomId, String userId) {
        return chatRoomJpaRepository.selectTargetMemberInfo(roomId,Long.parseLong(userId));
    }

    @Override
    public List<ChatLogDto> selectChatLog(String roomId) {
        List<ChatLog> list = chatLogJpaRepository.findByChatRoomIdOrderByCreatedTime(Long.parseLong(roomId));
        List<ChatLogDto> dtoList = new ArrayList<>();
        for (ChatLog chatLog : list) {
            dtoList.add(ChatLogDto.fromEntity(chatLog));
        }
        return dtoList;
    }

    @Transactional
    @Override
    public void updateReadCntChatLog(MemberDto memberDto, String roomId) {
        int result = chatLogJpaRepository.updateReadCntChatLog(memberDto.getName(), Long.parseLong(roomId));
    }

    @Override
    public MemberDto selectTargetInfo(String roomId, Long id) {
        return chatMemberJpaRepository.selectTargetInfo(roomId, id);
    }
}
