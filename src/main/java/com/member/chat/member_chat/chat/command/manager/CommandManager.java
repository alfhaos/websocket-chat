package com.member.chat.member_chat.chat.command.manager;

import com.member.chat.member_chat.chat.session.Session;

import java.io.IOException;

public interface CommandManager {

    void execute(String totalMessage, Session session) throws IOException;

}
