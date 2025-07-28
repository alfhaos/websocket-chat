import { useChatStore } from '../store/chatStore'
import { apiGetChats } from '@/services/ChatService'
import useSWRMutation from 'swr/mutation'
import type { GetChatsResponse } from '../types'
const socketMsgConvter = ({type, msgData}) => {

    switch (type) {
        case "PRIVATE":
            return {
                type: "PRIVATE",
                sender: msgData.sender,
                target: msgData.target,
                message: msgData.message,
            };
        case "group":
            return {
                type: "group",
                sender: msgData.sender,
                roomId: msgData.roomId,
                message: msgData.message,
            };
        default:
            throw new Error(`Unsupported message type: ${type}`);
    }
}

export default socketMsgConvter
