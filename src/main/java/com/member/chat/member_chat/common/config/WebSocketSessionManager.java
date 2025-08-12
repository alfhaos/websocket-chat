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
    public void addSession(String memberId, WebSocketSession session) {
        sessions.put(memberId, session);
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
    public void deleteAllChatRoomSession(WebSocketSession session) {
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

    public void deleteChatRoomSession(String chatRoomId, WebSocketSession session) {
        List<WebSocketSession> list = chatRoomSessions.get(chatRoomId);
        for (WebSocketSession webSocketSession : list) {
            if(webSocketSession.equals(session)){
                list.remove(webSocketSession);
                if (list.isEmpty()) {
                    chatRoomSessions.remove(chatRoomId);
                }

                break;
            }
        }
    }
}
