export type ChatType = 'personal' | 'groups'

export type Chat = {
    id: string
    name: string
    userId: string
    avatar: string
    unread: number
    time: number
    lastConversation: string
    muted: boolean
    chatType: ChatType
    groupId: string
}

export type Message = {
    id: string
    sender: {
        id: string
        name: string
        profile: string
    }
    message: string
    createDate: string
    myMessage: boolean
    showAvatar?: boolean
    readCnt: number
}

export type SelectedChat = {
    id?: string
    user?: {
        id: string
        name: string
        profile: string
    }
    chatType?: ChatType
    members?: {
        id: string
        name: string
        profile: string
    }
    previousChatRoomId?: string
}

export type Messages = Message[]

export type Conversation = {
    conversation: Messages
}

export type Conversations = Conversation[]

export type Chats = Chat[]

export type UserDetails = {
    id: string
    name: string
    email: string
    img: string
    role: string
    lastOnline: number
    status: string
    title: string
    personalInfo: {
        birthday: string
        phoneNumber: string
    }
    members: {
        id: string
        name: string
        img: string
        email: string
    }[]
}

export type GetChatsResponse = Chats

export type GetConversationResponse = Conversation

export type GetContactsResponse = UserDetails[]

export type GetContactDetailResponse = {
    userDetails: UserDetails
    media: {
        images: {
            id: string
            url: string
            name: string
        }[]
        files: {
            id: string
            name: string
            fileType: string
            srcUrl: string
            size: number
        }[]
        links: {
            id: string
            favicon: string
            title: string
            description: string
            url: string
        }[]
    }
}

// =========================================================================
export type ChatRoom = {
    roomId: number;
    members: {
        id: number;
        name: string;
        profile: string;
    }[];
    chatType: string;
    lastMessage: string;
    messageCnt: number;
    lastMessageDate: string;
};

export type ChatRoomListResponse = {
    success: boolean;
    message: string;
    data: ChatRoom[];
    timestamp: string;
};

export type memberIds = {
    memberId: []
}