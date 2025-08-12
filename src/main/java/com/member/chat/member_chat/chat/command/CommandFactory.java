package com.member.chat.member_chat.chat.command;

import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Component
public class CommandFactory {

    private final Map<String, WebSocketCommand> commandMap = new HashMap<>();

    @Autowired
    public CommandFactory(List<WebSocketCommand> commandList) {
        for (WebSocketCommand command : commandList) {
            String name = command.getClass().getName();
            if(name.equals(ReceiveChatCommand.class.getName())) {
                commandMap.put(COMMAND_CHAT_TYPE.RECEIVE.getValue(), command);
            } else if(name.equals(ReadChatCommand.class.getName())) {
                commandMap.put(COMMAND_CHAT_TYPE.READCHAT.getValue(), command);
            } else if(name.equals(NotifcationCommand.class.getName())) {
                commandMap.put(COMMAND_CHAT_TYPE.NOTIFICATION.getValue(), command);
            }  else if(name.equals(LeaveCommand.class.getName())) {
                commandMap.put(COMMAND_CHAT_TYPE.LEAVE.getValue(), command);
            }
        }
    }

    public WebSocketCommand getCommand(String type) {
        return commandMap.get(type);
    }
}
