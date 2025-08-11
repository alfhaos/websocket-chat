package com.member.chat.member_chat.chat.repository.jpa;

import com.member.chat.member_chat.chat.model.entity.ChatMember;
import com.member.chat.member_chat.chat.model.entity.ChatRoomMemberId;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMemberJpaRepository extends JpaRepository<ChatMember, ChatRoomMemberId> {

    @Query("SELECT cm.chatRoom.id " +
            "FROM ChatMember cm " +
            "WHERE cm.member.id = :userId")
    List<Long> selectMemberChatRoomsId(@Param("userId") Long userId);

    @Query(value = """
        SELECT
            MB.ID       AS id
            ,MB."name"  AS name
            ,MB.PROFILE AS profile
        FROM
            CHAT_MEMBER CM JOIN MEMBER MB ON CM.MEMBER_ID = MB.ID
        WHERE
            CM.CHAT_ROOM_ID = :roomId
            AND MEMBER_ID != :id
    """, nativeQuery = true)
    MemberDto selectTargetInfo(@Param("roomId") Long roomId,@Param("id") Long id);
}
