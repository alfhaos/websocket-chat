import { useChatStore } from '../store/chatStore'
import { apiGetChats } from '@/services/ChatService'
import useSWRMutation from 'swr/mutation'
import type { GetChatsResponse } from '../types'
import Cookies from 'js-cookie';
const socketMsgConvter = ({chatInfo, msgData}) => {
    const userName = Cookies.get('userName'); // 쿠키에서 userName 값 가져오기
    let type = chatInfo.chatType;

    switch (type) {
        case "PRIVATE":
            return {
                type: "PRIVATE",
                sender: userName,
                chatRoomId: chatInfo.id,
                target: chatInfo.user.name,
                message: msgData,
            };
        case "GROUP":
            return {
                type: "GROUP",
                sender: msgData.sender,
                chatRoomId: msgData.roomId,
                message: msgData,
            };
        default:
            throw new Error(`Unsupported message type: ${type}`);
    }
}

export default socketMsgConvter
