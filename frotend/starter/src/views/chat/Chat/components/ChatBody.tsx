import {useEffect, useMemo, useRef, useState} from 'react'
import Avatar from '@/components/ui/Avatar'
import Card from '@/components/ui/Card'
import type {ScrollBarRef} from '@/components/view/ChatBox'
import ChatBox from '@/components/view/ChatBox'
import StartConverstation from '@/assets/svg/StartConverstation'
import {useChatStore} from '../store/chatStore'
import {apiGetChatLog} from '@/services/ChatService'
import classNames from '@/utils/classNames'
import useResponsive from '@/utils/hooks/useResponsive'
import uniqueId from 'lodash/uniqueId'
import {TbChevronLeft} from 'react-icons/tb'
import type {ChatType, GetConversationResponse, Message} from '../types'
import ChatSocket from "@/views/chat/Chat/ChatSocket";
import {useSessionUser} from "@/store/authStore";

const getFileType = (file: File) => {
    console.log('file.type', file.type)
    switch (file.type) {
        case 'image/jpg':
        case 'image/jpeg':
        case 'image/png':
        case 'image/webp':
            return 'image'
        case 'video/mp4':
        case 'video/avi':
            return 'video'
        case 'audio/mp3':
        case 'audio/wav':
            return 'audio'
        default:
            return 'misc'
    }
}

const ChatBody = () => {
    const scrollRef = useRef<ScrollBarRef>(null)
    const selectedChat = useChatStore((state) => state.selectedChat)
    const conversationRecord = useChatStore((state) => state.conversationRecord)
    const pushConversationRecord = useChatStore(
        (state) => state.pushConversationRecord,
    )
    const setSelectedChat = useChatStore((state) => state.setSelectedChat)
    const pushConversationMessage = useChatStore(
        (state) => state.pushConversationMessage,
    )
    const setContactInfoDrawer = useChatStore(
        (state) => state.setContactInfoDrawer,
    )
    // eslint-disable-next-line @typescript-eslint/no-unused-vars
    const [_, setIsFetchingConversation] = useState(false)
    const [conversation, setConversation] = useState<Message[]>([])
    const user = useSessionUser((state) => state.user)
    const { smaller } = useResponsive()

    const scrollToBottom = () => {
        if (scrollRef.current) {
            scrollRef.current.scrollTop = scrollRef.current.scrollHeight
        }
    }

    const handleProfileClick = () => {
        setContactInfoDrawer({
            userId: selectedChat.user?.id as string,
            chatId: selectedChat.id as string,
            chatType: selectedChat.chatType as ChatType,
            open: true,
        })
    }

    const handlePushMessage = (message: Message) => {
        pushConversationMessage(selectedChat.id as string, message)
        setConversation((prevConversation) => {
            prevConversation.push(message)
            return structuredClone(prevConversation)
        })
    }

    const cardHeaderProps = {
        header: {
            content: (
                <div className="flex items-center gap-2">
                    {smaller.md && (
                        <button
                            className="text-xl hover:text-primary"
                            onClick={() => setSelectedChat({})}
                        >
                            <TbChevronLeft />
                        </button>
                    )}
                    <button
                        className="flex items-center gap-2"
                        role="button"
                        onClick={handleProfileClick}
                    >
                        <div>
                            <Avatar src={selectedChat.user?.profile} />
                        </div>
                        <div className="min-w-0 flex-1">
                            <div className="flex justify-between">
                                <div className="font-bold heading-text truncate">
                                    {selectedChat.user?.name}
                                </div>
                            </div>
                            <div>
                                {selectedChat?.chatType === 'groups'
                                    ? 'click here for group info'
                                    : 'last seen recently'}
                            </div>
                        </div>
                    </button>
                </div>
            ),
            className: 'bg-gray-100 dark:bg-gray-600 h-[100px]',
        },
    }

    // useEffect(() => {
    //     // const fetchConvesation = async () => {
    //     //     setIsFetchingConversation(true)
    //     //
    //     //     const record = conversationRecord.find(
    //     //         (item) => item.id === selectedChat.id,
    //     //     )
    //     //
    //     //     if (record) {
    //     //         setConversation(record.conversation)
    //     //     } else {
    //     //         const resp = await apiGetConversation<GetConversationResponse>({
    //     //             id: selectedChat.id as string,
    //     //         })
    //     //         setConversation(resp.conversation)
    //     //         pushConversationRecord(resp)
    //     //     }
    //     //
    //     //     setIsFetchingConversation(false)
    //     //     scrollToBottom()
    //     // }
    //
    //     if (selectedChat.id) {
    //         setConversation([])
    //         fetchConvesation()
    //     }
    //     // eslint-disable-next-line react-hooks/exhaustive-deps
    // }, [selectedChat.id, conversation])
    let webSocketRef = useRef<ChatSocket | null>(null);
    useEffect(() => {
        console.log(user);
        if (selectedChat.id) {
            setConversation([])
            fetchChat()
            webSocketRef.current = new ChatSocket();
        }
    }, [selectedChat.id])


    const fetchChat = async () => {
        const resp = await apiGetChatLog<GetConversationResponse>({
            id: selectedChat.id as number,
        })
        setConversation(resp.data)
        pushConversationRecord(resp)
    }
    const messageList = useMemo(() => {
        return conversation.map((item) => {
            console.log(item.myMessage)
            if (item.myMessage) {
                item.showAvatar = false
            }
            return item
        })
    }, [conversation])

    return (
        <div
            className={classNames(
                'w-full md:block',
                !selectedChat.id && 'hidden',
            )}
        >
            {selectedChat.id ? (
                <Card
                    className="flex-1 h-full max-h-full dark:border-gray-700"
                    bodyClass="h-[calc(100%-100px)] relative"
                    {...cardHeaderProps}
                >
                    <ChatBox
                        ref={scrollRef}
                        messageList={messageList}
                        placeholder="Enter a prompt here"
                        showAvatar={true}
                        avatarGap={true}
                        messageListClass="h-[calc(100%-100px)]"
                        bubbleClass="max-w-[300px]"
                    />
                </Card>
            ) : (
                <div className="flex-1 h-full max-h-full flex flex-col items-center justify-center rounded-2xl border border-gray-200 dark:border-gray-800">
                    <StartConverstation height={250} width={250} />
                    <div className="mt-10 text-center">
                        <h3>Start Chatting!</h3>
                        <p className="mt-2 text-base">
                            Pick a Conversation or Begin a New One
                        </p>
                    </div>
                </div>
            )}
        </div>
    )
}

export default ChatBody
