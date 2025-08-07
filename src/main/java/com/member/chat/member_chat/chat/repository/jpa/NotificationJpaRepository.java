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
           SELECT new com.member.chat.member_chat.chat.model.dto.NotificationDto(
        		CAST(nt.id AS string)                                       
        		,mb.name                                         
        		,CONCAT(mb.name, '님 께서 보낸 읽지않은 메세지가 있습니다.')
        		,TO_CHAR(nt.createdTime,'YYYY-MM-DD')                
        		,mb.profile                                        
        		,0                                                  
        		,''                                         
        		,''                                               
        		,'Y'                                                  
        		,nt.readYn)                                          
            FROM Notification nt 
            JOIN Member mb ON nt.member.id = mb.id
           WHERE
                nt.member.id = :memberId
       """)
    List<NotificationDto> selectNotificationList(@Param("memberId") Long memberId);

    Notification findByMemberAndTargetId(Member targetMember, long l);
}
