package com.member.chat.member_chat.member.model.entity;

import com.member.chat.member_chat.common.util.CommonCreateEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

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


    // 클라이언트 테스트용
    public Member(String name) {
        this.name = name;
    }
}
