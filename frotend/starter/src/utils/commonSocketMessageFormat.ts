type COMMAND_CHAT_TYPE = 'RECEIVE' | 'READCHAT' | 'NOTIFICATION' | 'LEAVE';

interface CommonMsg {
    commandChatType: COMMAND_CHAT_TYPE;
    data: any;
}

const commonFormatMessage = (commandChatType: COMMAND_CHAT_TYPE, data: any): CommonMsg => {
    return {
        commandChatType: commandChatType,
        data: data,
    };
};


export { commonFormatMessage, COMMAND_CHAT_TYPE, CommonMsg };