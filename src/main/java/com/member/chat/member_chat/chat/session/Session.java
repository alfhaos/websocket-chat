package com.member.chat.member_chat.chat.session;

import com.member.chat.member_chat.chat.command.CommandManager;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class Session {

    private final Socket socket;

    private final DataInputStream input;
    private final DataOutputStream output;

    private final CommandManager commandManager;

    private final SessionManager sessionManger;

    private boolean closed = false;

    private String username;

    public Session(Socket socket, DataInputStream input, DataOutputStream output, CommandManager commandManager, SessionManager sessionManger) {
        this.socket = socket;
        this.input = input;
        this.output = output;
        this.commandManager = commandManager;
        this.sessionManger = sessionManger;
        this.sessionManger.add(this);
    }
}
