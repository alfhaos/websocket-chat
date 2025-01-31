package com.member.chat.member_chat.chat.service;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.entity.ChatMember;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;
import com.member.chat.member_chat.chat.model.entity.ChatRoomMemberId;
import com.member.chat.member_chat.chat.repository.jpa.ChatMemberJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.ChatRoomJpaRepository;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
public class ChatServiceImplTest {

    @Autowired
    private ChatRoomJpaRepository chatRoomJpaRepository;

    @Autowired
    private ChatMemberJpaRepository chatMemberJpaRepository;

    @Autowired
    private MemberJpaRepository memberJpaRepository;

    @Autowired
    private ChatService chatService;


    //샘플 데이터 insert
    @Test
    @Rollback(value = false)
    @Transactional
    public void sampleChatRoomInsert() {
        String senderName = "sender";
        String targetName = "target";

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

        Optional<ChatRoom> foundChatRoom = chatRoomJpaRepository.findById(chatRoom.getId());
        Optional<ChatMember> foundChatMember1 = chatMemberJpaRepository.findById(senderMember.getId());
        Optional<ChatMember> foundChatMember2 = chatMemberJpaRepository.findById(targetMember.getId());

        assertTrue(foundChatRoom.isPresent(), "chatRoom DB에 저장되지 않았습니다.");
        assertTrue(foundChatMember1.isPresent(), "Sender가 DB에 저장되지 않았습니다.");
        assertTrue(foundChatMember2.isPresent(), "Target이 DB에 저장되지 않았습니다.");
    }

    @Test
    @Rollback(value = false)
    @Transactional
    public void chatRoomCreateProcessTest() {
        String sender = "sender";
        String target = "target";

        List<Long> result = chatService.checkPrivateChatRoom(sender, target);
        assertEquals(2, result.size());

    }
}