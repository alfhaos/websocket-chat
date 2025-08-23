package com.member.chat.member_chat.chat.model.entity;

import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.common.util.CommonCreateEntity;
import com.member.chat.member_chat.member.model.entity.Member;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Notification extends CommonCreateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("알림 pk")
    private Long id;

    @JoinColumn(name = "member_id")
    @ManyToOne(fetch = FetchType.LAZY)
    @Comment("알림 사용자 id")
    private Member member; // 알림 사용자 id

    @Column(nullable = false, name = "type")
    @Enumerated(EnumType.STRING)
    @Comment("알림 타입")
    private COMMAND_CHAT_TYPE type; // 읽음 여부

    @Column(nullable = false, name = "target_id")
    @Comment("알림 타겟 id")
    private Long targetId;

    @Column(nullable = false, name = "read_yn", columnDefinition = "boolean default false")
    @Comment("읽음 여부")
    private boolean readYn; // 읽음 여부


    public static Notification createNotification(Member member, Long targetId, String senderId) {

        Notification notification = Notification.builder()
                .member(member)
                .type(COMMAND_CHAT_TYPE.RECEIVE)
                .targetId(targetId)
                .readYn(false)
                .build();
        notification.setCreateUser(senderId);
        return notification;
    }

    public void updateDate() {
        this.setCreatedTime(LocalDateTime.now());
    }
}
