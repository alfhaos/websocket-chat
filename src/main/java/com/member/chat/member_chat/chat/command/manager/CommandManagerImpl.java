package com.member.chat.member_chat.chat.command.manager;

import com.member.chat.member_chat.chat.command.*;
import com.member.chat.member_chat.chat.session.Session;
import com.member.chat.member_chat.chat.session.SessionManager;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class CommandManagerImpl implements CommandManager{
    private static final String DELIMITER = "\\|";

    private static final Map<String, Command> commands = new HashMap<>();
    private static final Command defaultCommand = new DefaultCommand();
    public CommandManagerImpl() {
//        commands.put("/join", new JoinCommand());
//        commands.put("/exit", new ExitCommand());
//        commands.put("/user", new UserConnectCommand());
    }
    @Override
    public void execute(String totalMessage, Session session) throws IOException {
        String[] args = totalMessage.split(DELIMITER);
        String key = args[0];

        // NullObject Pattern
        Command command = commands.getOrDefault(key, defaultCommand);
        command.execute(args, session);
    }
}
