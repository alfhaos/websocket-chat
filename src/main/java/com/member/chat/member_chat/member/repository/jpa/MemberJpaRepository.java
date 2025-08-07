package com.member.chat.member_chat.member.repository.jpa;

import com.member.chat.member_chat.chat.model.dto.MessageForSenderDto;
import com.member.chat.member_chat.member.model.entity.Member;
import io.lettuce.core.dynamic.annotation.Param;
import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MemberJpaRepository extends JpaRepository<Member,Long> {
    // Spring Data JPA 쿼리 메서드 정의
    Optional<Member> findByName(String name);

    // Default 메서드에서 Optional 처리
    default Member findByNameOrThrow(String name) {
        return findByName(name)
                .orElseThrow(() -> new RuntimeException("User not found with name: " + name));
    }


    default Member findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }
    @Query(value = """
            SELECT
                M.*
            FROM CHAT_MEMBER CM
            JOIN CHAT_ROOM CR ON CM.CHAT_ROOM_ID = CR.ID
            JOIN MEMBER M ON CM.MEMBER_ID = M.ID
            WHERE CR.ID = :roomId
            AND CM.MEMBER_ID != :senderId
        """, nativeQuery = true)

    // 채팅방 멤버 조회
    Member findPrivateChatRoomMember(@Param("roomId") Long roomId, @Param("senderId") Long senderId);
}
