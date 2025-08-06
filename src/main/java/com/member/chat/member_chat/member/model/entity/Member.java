package com.member.chat.member_chat.member.model.entity;

import com.member.chat.member_chat.chat.model.entity.ChatMember;
import com.member.chat.member_chat.chat.model.entity.Notification;
import com.member.chat.member_chat.common.util.CommonCreateEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.util.List;
import java.util.Set;

@Entity
@Getter
@Table(name = "member")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Member extends CommonCreateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("사용자 pk")
    private Long id;
    
    @Comment("비밀번호")
    private String password;
    
    @Comment("이름")
    private String name;
    
    @Comment("프로필")
    private String profile;

    @OneToMany(mappedBy = "member")
    private Set<ChatMember> chatRooms; // 사용자가 속한 채팅방 목록

    @OneToMany(mappedBy = "member")
    private List<Notification> notifications; // 사용자가 받은 알림 목록


    // 클라이언트 테스트용
    public Member(String name) {
        this.name = name;
    }
}
