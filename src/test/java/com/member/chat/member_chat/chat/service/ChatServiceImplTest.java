package com.member.chat.member_chat.chat.service;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatLogDto;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;
import com.member.chat.member_chat.chat.model.dto.NotificationDto;
import com.member.chat.member_chat.chat.model.entity.ChatMember;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;
import com.member.chat.member_chat.chat.model.entity.ChatRoomMemberId;
import com.member.chat.member_chat.chat.model.entity.Notification;
import com.member.chat.member_chat.chat.repository.jpa.ChatMemberJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.ChatRoomJpaRepository;
import com.member.chat.member_chat.chat.repository.jpa.NotificationJpaRepository;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Optional;

import static com.member.chat.member_chat.chat.model.entity.Notification.createNotification;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@ActiveProfiles("test")
public class ChatServiceImplTest {

    @Autowired
    private ChatRoomJpaRepository chatRoomJpaRepository;

    @Autowired
    private ChatMemberJpaRepository chatMemberJpaRepository;

    @Autowired
    private MemberJpaRepository memberJpaRepository;
    @Autowired
    private NotificationJpaRepository notificationJpaRepository;
    @Autowired
    private ChatService chatService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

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
    public void selectChatRoomList() {
        String userId = "1";
        MemberDto memberDto = new MemberDto();
        memberDto.setId(Long.valueOf(userId));
        List<ChatRoomDto> result = chatService.selectChatRoomList(memberDto, CHAT_TYPE.PRIVATE);

        for (ChatRoomDto chatRoomDto : result) {
            System.out.println(chatRoomDto);
        }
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

    @Test
    @Rollback(value = true)
    @Transactional
    public void selectChatLog() {
        String roomId = "8";
        List<ChatLogDto> result = chatService.selectChatLog(roomId, null);

        for (ChatLogDto chatLogDto : result) {
            System.out.println(chatLogDto.toString());
        }
        assertTrue(result.size() > 1);

        MemberDto memberDto = new MemberDto();
        memberDto.setName("sender");

        chatService.updateReadCntChatLog(memberDto, roomId);
    }
    @Test
    @Rollback(value = true)
    @Transactional
    public void testRedisConnection() {
            // Redis에 키-값 저장
            redisTemplate.opsForValue().set("tt", "testValue");

            // Redis에서 값 조회
            String value = redisTemplate.opsForValue().get("tt");
            System.out.println(value);

    }

    @Test
    @Rollback(value = false)
    @Transactional
    public void notificationCreateTest() {

        Member targetMember = memberJpaRepository.findByNameOrThrow("target");

        ChatRoom chatRoom = chatRoomJpaRepository.findById(8L).orElseThrow(() -> new RuntimeException("Chat room not found"));

        Notification notification = createNotification(targetMember, chatRoom.getId(),"");
        notificationJpaRepository.save(notification);
        assertEquals(2L, notification.getId());

    }

    @Test
    @Rollback(value = true)
    @Transactional
    public void notificationCountTest() {
        Member targetMember = memberJpaRepository.findByNameOrThrow("target");
        int count = notificationJpaRepository.countTargetNotification(targetMember.getId());
        assertEquals(1, count);

    }

    @Test
    @Rollback(value = true)
    @Transactional
    public void notificationListTest() {
        Member targetMember = memberJpaRepository.findByNameOrThrow("target");
        List<NotificationDto> result = notificationJpaRepository.selectNotificationList(targetMember.getId());

        assertTrue(!result.isEmpty());

    }
}