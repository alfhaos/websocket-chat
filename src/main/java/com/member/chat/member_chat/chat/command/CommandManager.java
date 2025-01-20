package com.member.chat.member_chat.chat.command;

import com.member.chat.member_chat.chat.session.Session;

public interface CommandManager {

    void execute(String totalMessage, Session session);

}
