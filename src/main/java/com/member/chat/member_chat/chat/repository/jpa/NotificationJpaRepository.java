package com.member.chat.member_chat.chat.repository.jpa;

import com.member.chat.member_chat.chat.model.entity.Notification;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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
}
