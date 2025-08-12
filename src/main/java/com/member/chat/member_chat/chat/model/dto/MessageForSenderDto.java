package com.member.chat.member_chat.chat.model.dto;

import com.member.chat.member_chat.chat.model.entity.ChatLog;
import com.member.chat.member_chat.member.model.entity.Member;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageForSenderDto {
    private Long id;
    private Sender sender;
    private String message;
    private String createDate;
    private boolean myMessage;
    private Boolean showAvatar;
    private String senderKey;
    private Long chatRoomId;
    private int readCnt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Sender {
        private String id;
        private String name;
        private String profile;
    }

    public static MessageForSenderDto fromMemssage(ChatLog chatLog, Member member) {

        return MessageForSenderDto.builder()
                .id(chatLog.getId())
                .sender(Sender.builder()
                        .id(member.getId().toString())
                        .name(member.getName())
                        .profile(member.getProfile())
                        .build())
                .message(chatLog.getMessage())
                .createDate(chatLog.getCreatedTime().toString())
                .myMessage(true)
                .showAvatar(true)
                .chatRoomId(chatLog.getChatRoom().getId())
                .readCnt(chatLog.getReadCnt())
                .build();
    }
}