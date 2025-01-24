package com.member.chat.member_chat.chat.command;

import com.member.chat.member_chat.chat.session.Session;
import com.member.chat.member_chat.chat.session.SessionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
public class UserConnectCommand implements Command{

    private final SessionManager sessionManager;

    public UserConnectCommand(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public void execute(String[] args, Session session) throws IOException {
        String username = args[1];
        //session.setUsername(username);
        //sessionManager.sendAll();
    }
}
