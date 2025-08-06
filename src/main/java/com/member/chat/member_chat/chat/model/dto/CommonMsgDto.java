package com.member.chat.member_chat.chat.model.dto;

import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CommonMsgDto {

    private COMMAND_CHAT_TYPE commandChatType;
    private Object data;

    public CommonMsgDto(COMMAND_CHAT_TYPE commandChatType, Object data) {
        this.commandChatType = commandChatType;
        this.data = data;
    }
}
