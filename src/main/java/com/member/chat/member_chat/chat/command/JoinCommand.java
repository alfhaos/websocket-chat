package com.member.chat.member_chat.chat.command;

import com.member.chat.member_chat.chat.session.Session;
import com.member.chat.member_chat.chat.session.SessionManager;

import java.io.IOException;

public class JoinCommand implements Command{

    private final SessionManager sessionManager;

    public JoinCommand(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public void execute(String[] args, Session session) throws IOException {
        String username = args[1];
        //session.setUsername(username);
        //sessionManager.sendAll();
    }
}
