package com.member.chat.member_chat.chat.repository.jpa;

import com.member.chat.member_chat.chat.model.dto.ChatLogDto;
import com.member.chat.member_chat.chat.model.entity.ChatLog;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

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

    @Query(value = """
        SELECT
            CL.ID AS id
            ,M.ID AS memberId
            ,M.NAME AS name
            ,M.PROFILE AS profile
            ,CL.MESSAGE AS message
            ,TO_CHAR(CL.CREATED_TIME, 'YYYY-MM-DD HH24:MI:SS') AS createTime
            ,CASE
                WHEN M.NAME = :name 
                THEN TRUE
                ELSE FALSE
            END AS isMyMessage
            ,CL.READ_CNT AS readCnt
        FROM
            CHAT_LOG CL JOIN MEMBER M
            ON CL.CREATE_USER = M.NAME
        WHERE
            CL.CHAT_ROOM_ID = :id
        ORDER BY
            CL.ID ASC
    """, nativeQuery = true)
    List<Map<String, Object>> selectChatLog(@Param("id")long id, @Param("name") String name);
}
