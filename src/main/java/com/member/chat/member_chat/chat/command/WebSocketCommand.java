package com.member.chat.member_chat.chat.command;

import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;

public interface WebSocketCommand {
    void execute(WebSocketSession session, ChatMessageDto chatMessage) throws IOException;
}
