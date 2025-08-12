package com.member.chat.member_chat.chat.model.constants;

import lombok.Getter;

@Getter
public enum COMMAND_CHAT_TYPE {

    READCHAT("READCHAT", "read all chat"),
    NOTIFICATION("NOTIFICATION", "noti"),
    SEND("SEND CAHT", "send message"),
    RECEIVE("RECEIVE", "receive message"),
    LEAVE("LEAVE", "leave chat room");

    private final String value;
    private final String message;

    COMMAND_CHAT_TYPE(String value, String message) {
        this.value = value;
        this.message = message;
    }
}
