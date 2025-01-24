package com.member.chat.member_chat.chat.session;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@NoArgsConstructor
@AllArgsConstructor
public class SessionManager {
    private List<Session> sessions = new ArrayList<>();
    public synchronized void add(Session session) { sessions.add(session); }

    public synchronized void remove(Session session) { sessions.remove(session); }

    public synchronized void closeAll() {
        for (Session session : sessions) {
            session.close();
        }
        sessions.clear();
    }
}
