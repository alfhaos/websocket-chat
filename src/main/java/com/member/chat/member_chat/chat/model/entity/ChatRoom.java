package com.member.chat.member_chat.chat.model.entity;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.util.Set;

@Entity
@NoArgsConstructor
@Getter
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("채팅방 pk")
    private Long id;
    @Comment("타입")
    @Enumerated(EnumType.STRING)
    private CHAT_TYPE type;
    @OneToMany(mappedBy = "chatRoom")
    private Set<ChatMember> members; // 채팅방에 속한 사용자들

    public ChatRoom(CHAT_TYPE type) {
        this.type = type;
    }

    public Long getId() {
        return id;
    }
}
