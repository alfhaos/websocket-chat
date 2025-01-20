package com.member.chat.member_chat.chat.session;

import java.util.ArrayList;
import java.util.List;

public class SessionManager {

    private List<Session> sessions = new ArrayList<>();
    public synchronized void add(Session session) { sessions.add(session); }

    public synchronized void remove(Session session) { sessions.remove(session); }


}
