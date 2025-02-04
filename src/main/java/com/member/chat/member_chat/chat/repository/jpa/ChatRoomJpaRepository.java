package com.member.chat.member_chat.chat.repository.jpa;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;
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

    @Query(value = """
        SELECT 
            CM.CHAT_ROOM_ID AS roomId,
            CR."type"       AS chatType,
            CL.MESSAGE      AS lastMessage,
            (SELECT COUNT(*) FROM CHAT_LOG WHERE CHAT_ROOM_ID = CM.CHAT_ROOM_ID AND READ_CNT != 0) AS readCnt,
            TO_CHAR(CL.CREATED_TIME, 'YYYY-MM-DD') AS lastMessageDate
        FROM CHAT_MEMBER CM
        JOIN CHAT_ROOM CR ON CM.CHAT_ROOM_ID = CR.ID
        JOIN CHAT_LOG CL ON CM.CHAT_ROOM_ID = CL.CHAT_ROOM_ID
        WHERE CM.MEMBER_ID = :memberId
        AND CL.ID = (
            SELECT MAX(ID)
            FROM CHAT_LOG
            WHERE CHAT_ROOM_ID = CM.CHAT_ROOM_ID
        )
        """, nativeQuery = true)
    List<ChatRoomDto> selectChatRoomListByUserName(@Param("memberId") String memberId);

    default ChatRoom findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new RuntimeException("ChatRoom not found with id: " + id));
    }
}
