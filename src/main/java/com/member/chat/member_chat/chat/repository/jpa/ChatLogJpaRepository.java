package com.member.chat.member_chat.chat.repository.jpa;

import com.member.chat.member_chat.chat.model.dto.ChatLogDto;
import com.member.chat.member_chat.chat.model.entity.ChatLog;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ChatLogJpaRepository extends JpaRepository<ChatLog, Long> {
    List<ChatLog> findByChatRoomIdOrderByCreatedTime(Long roomId);
    @Query(value = """
        UPDATE CHAT_LOG SET 
        read_cnt = 0
        WHERE
            chat_room_id = :roomId
            AND create_user != :userName
        """, nativeQuery = true)
    @Transactional
    @Modifying
    int updateReadCntChatLog(@Param("userName") String userName, @Param("roomId") long roomId);
}
