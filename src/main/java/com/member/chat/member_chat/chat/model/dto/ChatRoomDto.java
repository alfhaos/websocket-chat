package com.member.chat.member_chat.chat.model.dto;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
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

    public Long getRoomId() {
        return roomId;
    }

    public List<MemberDto> getMembers() {
        return members;
    }

    public CHAT_TYPE getChatType() {
        return chatType;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public Long getMessageCnt() {
        return messageCnt;
    }

    public String getLastMessageDate() {
        return lastMessageDate;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public void setMembers(List<MemberDto> members) {
        this.members = members;
    }

    public void setChatType(CHAT_TYPE chatType) {
        this.chatType = chatType;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public void setMessageCnt(Long messageCnt) {
        this.messageCnt = messageCnt;
    }

    public void setLastMessageDate(String lastMessageDate) {
        this.lastMessageDate = lastMessageDate;
    }

    // 채팅방 목록 조회 생성자
    public ChatRoomDto(Long roomId, String chatType, String lastMessage, Long messageCnt, String lastMessageDate) {
        this.roomId = roomId;
        this.chatType = CHAT_TYPE.valueOf(chatType);
        this.lastMessage = lastMessage;
        this.messageCnt = messageCnt;
        this.lastMessageDate = lastMessageDate;
    }
}
