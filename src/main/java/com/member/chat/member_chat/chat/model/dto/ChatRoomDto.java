package com.member.chat.member_chat.chat.model.dto;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.entity.ChatRoom;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Getter
@Setter
public class ChatRoomDto {
    private Long roomId;
    private List<MemberDto> members;

    // 채팅방 구분
    @Enumerated(EnumType.STRING)
    private CHAT_TYPE chatType;

    // 해당 채팅방 마지막 메세지
    private String lastMessage;

    // 읽지않은 메세지 갯수
    private Long messageCnt;

    // 마지막 메세지 시간
    private String lastMessageDate;

    // 채팅방 목록 조회 생성자
    public ChatRoomDto(Long roomId, String chatType, String lastMessage, Long messageCnt, String lastMessageDate) {
        this.roomId = roomId;
        this.chatType = CHAT_TYPE.valueOf(chatType);
        this.lastMessage = lastMessage;
        this.messageCnt = messageCnt;
        this.lastMessageDate = lastMessageDate;
    }


    public static ChatRoomDto fromEntity(ChatRoom chatRoom) {
        return ChatRoomDto.builder()
                .roomId(chatRoom.getId())
                .chatType(chatRoom.getType())
                .build();
    }
}
