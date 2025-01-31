package com.member.chat.member_chat.chat.repository.jpa;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;
import com.member.chat.member_chat.member.model.entity.Member;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

import static com.member.chat.member_chat.chat.model.constants.CHAT_TYPE.*;

public interface ChatRoomJpaRepository extends JpaRepository<ChatRoom, Long> {

    @Query("SELECT cr.id FROM ChatRoom cr " +
           "JOIN cr.members cm " +
           "JOIN cm.member m " +
           "WHERE m.name IN :members " +
            "AND cr.type = :chatType")
    List<Long> checkPrivateChatRoom(@Param("members") List<String> members, @Param("chatType") CHAT_TYPE chatType);

    default ChatRoom findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new RuntimeException("ChatRoom not found with id: " + id));
    }
}
