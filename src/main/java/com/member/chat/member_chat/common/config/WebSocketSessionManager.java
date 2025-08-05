package com.member.chat.member_chat.common.config;

import lombok.Getter;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Component
public class WebSocketSessionManager {
    private final Map<String, WebSocketSession> sessions = new HashMap<>();
    private final Map<String, List<WebSocketSession>> chatRoomSessions = new HashMap<>();
    public void addSession(WebSocketSession session) {
        sessions.put(session.getId(), session);
    }

    public void removeSession(String id) {
        sessions.remove(id);
    }

    public WebSocketSession getSession(String id) {
        return sessions.get(id);
    }

    public void addChatRoomSession(String roomId, WebSocketSession session) {
        List<WebSocketSession> temp = chatRoomSessions.get(roomId)  == null ? new ArrayList<>()  : chatRoomSessions.get(roomId);
        temp.add(session);
        chatRoomSessions.put(roomId, temp);
    }
    public void deleteChatRoomSession(WebSocketSession session) {
        for (String s : chatRoomSessions.keySet()) {
            List<WebSocketSession> temp = chatRoomSessions.get(s);
            if (temp != null) {
                temp.remove(session);
                if (temp.isEmpty()) {
                    chatRoomSessions.remove(s);
                }
            }
        }
    }
}
