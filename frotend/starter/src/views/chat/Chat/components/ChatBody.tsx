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
import {useWebSocket, useWebSocketEvents} from "@/components/layouts/PostLoginLayout/components/CollapsibleSide";
import socketMsgConvter from "@/views/chat/Chat/hooks/socketMsgConvter";
import {commonFormatMessage} from "@/utils/commonSocketMessageFormat";
import {undefined} from "zod";
const ChatBody = () => {
    const selectedChatType = useChatStore((state) => state.selectedChatType)
    const socket = useWebSocket();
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

    const WebSocketEventEmitter = useWebSocketEvents();

    //Message from server: {"type":"PRIVATE","sender":"sender","target":"target","message":"우웩","chatRoomId":1,"commandType":"RECEIVE"}

    useEffect(() => {
        scrollToBottom()
           const handleMessage = (data: string) => {

            const parsedData = JSON.parse(data);
            if (parsedData.commandChatType === 'RECEIVE') {
                console.log("서버로부터 메세지 받음: " , parsedData.data)
                // 채팅 메시지 처리 로직
                handlePushMessage(parsedData.data);
                scrollToBottom();
            } else if(parsedData.commandChatType === 'READCHAT') {
                let data = parsedData.data;
                console.log("서버로부터 상대방이 메세지를 읽었다는 알림을 받음: " , parsedData.data)
                console.log("선택한 채팅방: " , selectedChat);

                if(selectedChat.id === data.chatRoomId) {
                    console.log("일치함")
                    // 현재 채팅방과 일치하는 경우
                    setConversation((prevConversation) => {
                        return prevConversation.map((message) => {
                            return {
                                ...message,
                                readCnt: 0, // 읽음 처리
                            };
                        });
                    });
                }
            }
        };

        WebSocketEventEmitter.on('message', handleMessage);

        return () => {
            WebSocketEventEmitter.off('message', handleMessage);
        };
    }, [WebSocketEventEmitter]);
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
        // 데이터 변환 로직
        const transformedMessage: Message = {
            id: message.id,
            sender: {
                id: String(message.sender.id), // id를 문자열로 변환
                name: message.sender.name,
                profile: message.sender.profile,
            },
            createDate: message.createDate.replace('T', ' ').split('.')[0], // ISO 형식 변환
            message: message.message,
            myMessage: message.myMessage || false, // 기본값 설정
            showAvatar: message.showAvatar !== undefined ? message.showAvatar : true, // 기본값 설정
            readCnt: message.readCnt,
        };
        setConversation((prevConversation) => {
              return [...prevConversation, transformedMessage];
        });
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
                            <Avatar src={selectedChatType === "personal" ? selectedChat.user?.profile : 'http://localhost:8080/profile/group.png'} />
                            {/*<Avatar src={selectedChat.user?.profile} />*/}
                        </div>
                        <div className="min-w-0 flex-1">
                            <div className="flex justify-between">
                                <div className="font-bold heading-text truncate">
                                    {selectedChatType === "personal" ? selectedChat.user?.name : "Group Chat"}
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

        // 채팅방 변경시 서버에서 채팅방 세션제외를 위한 socket 통신
        if (socket && socket.readyState === WebSocket.OPEN && selectedChat.previousChatRoomId) {
            let result = commonFormatMessage("LEAVE", selectedChat.previousChatRoomId);
            console.log(result)
            // 메시지를 JSON 문자열로 변환하여 전송
            socket.send(JSON.stringify(result));
        }

        if (selectedChat.id) {
            setConversation([])
            fetchChat()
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
