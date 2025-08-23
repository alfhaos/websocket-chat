package com.member.chat.member_chat.chat.repository.jpa;

import com.member.chat.member_chat.chat.model.dto.NotificationDto;
import com.member.chat.member_chat.chat.model.entity.Notification;
import com.member.chat.member_chat.member.model.entity.Member;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NotificationJpaRepository extends JpaRepository<Notification, Long> {
    

    default Notification findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new RuntimeException("ChatRoom not found with id: " + id));
    }

    @Query(value = """
        SELECT
            COUNT(*)
        FROM NOTIFICATION NT
        WHERE NT.MEMBER_ID = :memberId
       """, nativeQuery = true)
    int countTargetNotification(@Param("memberId") Long memberId);
    @Query(value = """
   SELECT 
       CAST(nt.id AS TEXT) AS id,
       mb.name AS target,
       CONCAT(mb.name, '님 께서 보낸 읽지않은 메세지가 있습니다.') AS description,
       TO_CHAR(nt.created_time, 'YYYY-MM-DD') AS date,
       mb.profile AS image,
       0 AS type,
       '' AS location,
       '' AS locationLabel,
       'Y' AS status,
       nt.read_yn AS readed
   FROM NOTIFICATION nt
   JOIN MEMBER mb ON nt.create_user = CAST(mb.id AS TEXT)
   WHERE nt.member_id = :memberId
   """, nativeQuery = true)
    List<NotificationDto> selectNotificationList(@Param("memberId") Long memberId);

    Notification findByMemberAndTargetId(Member targetMember, long l);
}
