package com.member.chat.member_chat.chat.model.entity;

import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.common.util.CommonCreateEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatLog extends CommonCreateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Comment("채팅 pk")
    private Long id;
    @ManyToOne
    @JoinColumn(name = "chat_room_id", nullable = false)
    private ChatRoom chatRoom;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @ColumnDefault("1")
    private int readCnt;


    public static ChatLog buildEntity(ChatRoom chatRoom, ChatMessageDto dto) {

        ChatLog entity = ChatLog.builder()
                .chatRoom(chatRoom)
                .message(dto.getMessage())
                .readCnt(1)
                .build();
        entity.setCreateUser(dto.getSender());
        return entity;
    }

    public Long getId() {
        return id;
    }

    public ChatRoom getChatRoom() {
        return chatRoom;
    }

    public String getMessage() {
        return message;
    }

    public int getReadCnt() {
        return readCnt;
    }
}
