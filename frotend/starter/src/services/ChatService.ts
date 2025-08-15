import ApiService from './ApiService'
import {memberIds} from "@/views/chat/Chat/types";

export async function apiGetChats<T>() {
    return ApiService.fetchDataWithAxios<T>({
        url: '/api/chats',
        method: 'get',
    })
}

export async function apiGetConversation<T>({ id }: { id: string }) {
    return ApiService.fetchDataWithAxios<T>({
        url: `/api/conversation/${id}`,
        method: 'get',
    })
}

export async function apiGetContacts<T>() {
    return ApiService.fetchDataWithAxios<T>({
        url: `/api/contacts`,
        method: 'get',
    })
}

export async function apiGetContactDetails<T>({ id }: { id: string }) {
    return ApiService.fetchDataWithAxios<T>({
        url: `/api/contacts/${id}`,
        method: 'get',
    })
}

// ======================================================================================
export async function apiGetChatList<T>(type: string) {
    return ApiService.fetchDataWithAxios<T>({
        url: `/chat/chatRoomList?type=${type}`,
        method: 'get',
    })
}
export async function apiGetNewChatList<T>() {
    return ApiService.fetchDataWithAxios<T>({
        url: `/chat/newChatList`,
        method: 'get',
    })
}
export async function apiGetChatLog<T>({ id }: { id: number }) {
    return ApiService.fetchDataWithAxios<T>({
        url: `/chat/chatLog/${id}`,
        method: 'get',
    })
}
export async function apiCreateNewChatRoom<T>(data: memberIds) {
    return ApiService.fetchDataWithAxios<T>({
        url: `/chat/createNewChatRoom`,
        method: 'post',
        data
    })
}