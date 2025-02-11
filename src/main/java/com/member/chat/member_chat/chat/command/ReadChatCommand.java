package com.member.chat.member_chat.chat.command;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class ReadChatCommand implements WebSocketCommand{

    @Override
    public void execute(WebSocketSession session, ChatMessageDto chatMessage) throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        String response = mapper.writeValueAsString(chatMessage);
        session.sendMessage(new TextMessage(response));

    }
}
