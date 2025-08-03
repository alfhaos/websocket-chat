package com.member.chat.member_chat.chat.model.dto;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ChatMessageDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String type;
    private String sender;
    private String target;
    private String message;
    private Long chatRoomId;

    private String commandType;
    // 발신자 고유 키
    private String senderKey;

}
