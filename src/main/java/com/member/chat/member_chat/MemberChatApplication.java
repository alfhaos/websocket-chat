package com.member.chat.member_chat;

import com.member.chat.member_chat.chat.command.manager.CommandManager;
import com.member.chat.member_chat.chat.command.manager.CommandManagerImpl;
import com.member.chat.member_chat.chat.server.Server;
import com.member.chat.member_chat.chat.session.SessionManager;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;

@SpringBootApplication
public class MemberChatApplication {

    private static final int PORT = 1234;

    public static void main(String[] args) throws IOException {
        SpringApplication.run(MemberChatApplication.class, args);
        
//        SessionManager sessionManager = new SessionManager();
//        CommandManager commandManager = new CommandManagerImpl(sessionManager);
//        Server server = new Server(PORT, sessionManager, commandManager);
//
//        server.start();
    }

}
