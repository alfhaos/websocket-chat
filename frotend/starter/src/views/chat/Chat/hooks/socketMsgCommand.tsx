import { useChatStore } from '../store/chatStore'
import { apiGetChats } from '@/services/ChatService'
import useSWRMutation from 'swr/mutation'
import type { GetChatsResponse } from '../types'
import {createContext, useContext, useState} from "react";

// Command Consumer 훅
export const socketMsgCommand = ({type, target, message}) => {
    const jsonMessage = {
        type,
        target,
        message,
    };
        return JSON.stringify(jsonMessage);
};

export default socketMsgCommand
