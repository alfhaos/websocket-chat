package com.member.chat.member_chat.chat.command;

import com.member.chat.member_chat.chat.session.Session;

import java.io.IOException;

public interface Command {
        void execute(String[] args, Session session) throws IOException;
}
