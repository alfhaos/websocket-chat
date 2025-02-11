package com.member.chat.member_chat.chat.model.dto;

import com.member.chat.member_chat.chat.model.entity.ChatLog;
import com.member.chat.member_chat.common.util.date.DateFormatUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ChatLogDto {

    private Long chatLogId;
    private String sender;
    private String createDate;
    private String message;
    private int readCnt;


    public static ChatLogDto fromEntity(ChatLog entity) {

        return ChatLogDto.builder()
                .chatLogId(entity.getId())
                .sender(entity.getCreateUser())
                .createDate(DateFormatUtil.time(entity.getCreatedTime()))
                .message(entity.getMessage())
                .readCnt(entity.getReadCnt())
                .build();
    }

    public Long getChatLogId() {
        return chatLogId;
    }

    public String getSender() {
        return sender;
    }

    public String getCreateDate() {
        return createDate;
    }

    public String getMessage() {
        return message;
    }

    public int getReadCnt() {
        return readCnt;
    }

    public void setChatLogId(Long chatLogId) {
        this.chatLogId = chatLogId;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setReadCnt(int readCnt) {
        this.readCnt = readCnt;
    }
}
