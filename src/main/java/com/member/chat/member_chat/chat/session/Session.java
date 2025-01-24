package com.member.chat.member_chat.chat.session;

import com.member.chat.member_chat.chat.command.manager.CommandManager;
import com.member.chat.member_chat.member.model.entity.Member;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import static com.member.chat.member_chat.common.util.SocketUtil.closeAll;
import static com.member.chat.member_chat.util.MyLogger.log;

public class Session implements Runnable {

    private final Socket socket;
    private Member member;

    private final DataInputStream input;
    private final DataOutputStream output;

    private final SessionManager sessionManager;
    private final CommandManager commandManager;

    private boolean closed = false;

    public Session(Socket socket, SessionManager sessionManager, CommandManager commandManager) throws IOException {
        this.socket = socket;
        this.input = new DataInputStream(socket.getInputStream());
        this.output = new DataOutputStream(socket.getOutputStream());
        this.commandManager = commandManager;
        this.sessionManager = sessionManager;
        sessionManager.add(this);
    }

    public void send(String message) throws IOException {
        log("server -> client: " + message);
        output.writeUTF(message);
    }
    public void close() {
        if (closed) {
            return;
        }
        closeAll(socket, input, output);
        closed = true;
        log("연결 종료: " + socket);
    }

    @Override
    public void run() {
         try {
            while (true) {
                // 클라이언트로부터 문자 받기
                String received = input.readUTF();
                log("client -> server: " + received);

                commandManager.execute(received, this);
            }
        } catch (IOException e) {
            log(e);
        } finally {
            sessionManager.remove(this);
            close();
        }
    }
    public Member getMember() {
        return member;
    }
}
