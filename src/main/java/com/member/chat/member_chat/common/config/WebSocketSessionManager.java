package com.member.chat.member_chat.common.config;

import lombok.Getter;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;
import java.util.Map;

@Getter
@Component
public class WebSocketSessionManager {
    private final Map<String, WebSocketSession> sessions = new HashMap<>();
    public void addSession(String userName, WebSocketSession session) {
        sessions.put(userName, session);
    }

    public void removeSession(String userName) {
        sessions.remove(userName);
    }

    public WebSocketSession getSession(String userName) {
        return sessions.get(userName);
    }

}
