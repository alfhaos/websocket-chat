package com.member.chat.member_chat.chat.model.dto;

import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoomDto {
    private Long roomId;
    private List<MemberDto> members;

    // 채팅방 구분
    private CHAT_TYPE chatType;

    // 해당 채팅방 마지막 메세지
    private String lastMessage;

    // 읽지않은 메세지 갯수
    private int readCnt;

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

    public int getReadCnt() {
        return readCnt;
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

    public void setReadCnt(int readCnt) {
        this.readCnt = readCnt;
    }

    public void setLastMessageDate(String lastMessageDate) {
        this.lastMessageDate = lastMessageDate;
    }

    public ChatRoomDto(Long roomId, CHAT_TYPE chatType, String lastMessage, int readCnt, String lastMessageDate) {
        this.roomId = roomId;
        this.chatType = chatType;
        this.lastMessage = lastMessage;
        this.readCnt = readCnt;
        this.lastMessageDate = lastMessageDate;
    }
}
