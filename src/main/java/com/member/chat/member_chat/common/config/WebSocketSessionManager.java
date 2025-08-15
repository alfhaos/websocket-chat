package com.member.chat.member_chat.common.config;

import lombok.Getter;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.*;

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

        try {
            for (String s : chatRoomSessions.keySet()) {
                List<WebSocketSession> temp = chatRoomSessions.get(s);
                if (temp != null) {
                    temp.remove(session);
                    if (temp.isEmpty()) {
                        chatRoomSessions.remove(s);
                    }
                }
            }
        } catch (ConcurrentModificationException e) {
            // ConcurrentModificationException 방지
            // chatRoomSessions를 순회하면서 세션을 제거할 때 발생할 수 있는 예외 처리
            // 이 경우에는 그냥 무시하고 넘어간다.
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
