package com.member.chat.member_chat.chat.repository.jpa;

import com.member.chat.member_chat.chat.model.entity.ChatMember;
import com.member.chat.member_chat.chat.model.entity.ChatRoomMemberId;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMemberJpaRepository extends JpaRepository<ChatMember, ChatRoomMemberId> {

    @Query("SELECT cm.chatRoom.id " +
            "FROM ChatMember cm " +
            "WHERE cm.member.id = :userId")
    List<Long> selectMemberChatRoomsId(@Param("userId") Long userId);
}
