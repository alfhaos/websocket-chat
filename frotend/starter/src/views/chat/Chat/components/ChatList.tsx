import type {ChangeEvent} from 'react'
import {useEffect, useRef, useState} from 'react'
import Avatar from '@/components/ui/Avatar'
import Badge from '@/components/ui/Badge'
import ScrollBar from '@/components/ui/ScrollBar'
import ChatSegment from './ChatSegment'
import NewChat from './NewChat'
import {useChatStore} from '../store/chatStore'
import classNames from '@/utils/classNames'
import useDebounce from '@/utils/hooks/useDebounce'
import {TbSearch, TbVolumeOff, TbX} from 'react-icons/tb'
import type {ChatType} from '../types'
import {ChatRoomListResponse} from "../types";
import useSWR, {mutate} from "swr";
import {apiGetChatList} from "@/services/ChatService";

const ChatList = () => {
    const chats = useChatStore((state) => state.chats)
    const selectedChat = useChatStore((state) => state.selectedChat)
    const setSelectedChat = useChatStore((state) => state.setSelectedChat)
    const setMobileSidebar = useChatStore((state) => state.setMobileSidebar)
    const selectedChatType = useChatStore((state) => state.selectedChatType)
    const setSelectedChatType = useChatStore(
        (state) => state.setSelectedChatType,
    )
    const setChatRead = useChatStore((state) => state.setChatRead)

    const inputRef = useRef<HTMLInputElement>(null)

    const [showSearchBar, setShowSearchBar] = useState(false)
    const [queryText, setQueryText] = useState('')

    const handleChatClick = ({
        id,
        user,
        chatType,
    }: {
        id: string
        user: { id: string; profile: string; name: string }
        chatType: ChatType
    }) => {
        // 현재 선택된 채팅방 ID를 이전 채팅방 ID로 저장
        const previousChatRoomId = selectedChat.id;

        // 새로운 채팅방 선택
        setSelectedChat({
            id,
            user,
            chatType,
            previousChatRoomId, // 이전 채팅방 ID 추가
        });
        setMobileSidebar(false);
    };

    function handleDebounceFn(e: ChangeEvent<HTMLInputElement>) {
        if (e.target.value.length > 0) {
            setSelectedChatType('')
        }

        if (e.target.value.length === 0) {
            setSelectedChatType('personal')
        }

        setQueryText(e.target.value)
    }

    const debounceFn = useDebounce(handleDebounceFn, 500)

    const handleInputChange = (e: ChangeEvent<HTMLInputElement>) => {
        debounceFn(e)
    }

    useEffect(() => {
        mutate(['/api/chat/chatRoomList']);
    }, [selectedChatType])
    const handleSearchToggleClick = () => {
        setShowSearchBar(!showSearchBar)
    }

    const { data: chatRoomList, isLoading  } = useSWR(
        ['/api/chat/chatRoomList'],
        () => apiGetChatList<ChatRoomListResponse>(selectedChatType)
    )
    const updateChatRoomList = (newData: ChatRoomListResponse[]) => {
        // SWR 캐시를 업데이트
        mutate(['/api/chat/chatRoomList'], newData, false);
    };
    return (
        <div className="flex flex-col justify-between h-full">
            <div className="mb-4">
                <div className="flex items-center justify-between mb-4">
                    {showSearchBar ? (
                        <input
                            ref={inputRef}
                            className="flex-1 h-full placeholder:text-gray-400 placeholder:text-base placeholder:font-normal bg-transparent focus:outline-none heading-text font-bold"
                            placeholder="Search chat"
                            onChange={handleInputChange}
                        />
                    ) : (
                        <h4>Chat</h4>
                    )}
                    <button
                        className="close-button text-lg"
                        type="button"
                        onClick={handleSearchToggleClick}
                    >
                        {showSearchBar ? <TbX /> : <TbSearch />}
                    </button>
                </div>
                <ChatSegment />
            </div>
            <ScrollBar className="h-[calc(100%-150px)] overflow-y-auto">
                <div className="flex flex-col gap-2 h-full">
                    {chatRoomList && chatRoomList.data
                        .map((item) => (
                            <div
                                key={item.roomId}
                                className={classNames(
                                    'py-3 px-2 flex items-center gap-2 justify-between rounded-xl hover:bg-gray-100 dark:hover:bg-gray-700 relative cursor-pointer select-none',
                                    selectedChat.id === item.roomId &&
                                        'bg-gray-100 dark:bg-gray-700',
                                )}
                                role="button"
                                onClick={() =>
                                    handleChatClick({
                                        id: item.roomId,
                                        user: {
                                            id: item.members[0].id,
                                            profile: item.members[0].profile,
                                            name: item.members[0].name,
                                        },
                                        chatType: item.chatType,
                                    })
                                }
                            >
                                <div className="flex items-center gap-2 min-w-0 flex-1">
                                    <div>
                                        <Avatar src={selectedChatType === "personal" ? item.members[0].profile : 'http://localhost:8080/profile/group.png'} />
                                    </div>
                                    <div className="min-w-0 flex-1">
                                        <div className="flex justify-between">
                                            <div className="font-bold heading-text truncate flex gap-2 items-center">
                                                <span>{selectedChatType === "personal" ? item.members[0].name : item.members.map((member) => member.name).join(', ')
                                                }</span>
                                                {item.muted && (
                                                    <TbVolumeOff className="opacity-60" />
                                                )}
                                            </div>
                                        </div>
                                        <div className="truncate">
                                            {item.lastMessage}
                                        </div>
                                    </div>
                                </div>
                                <div className="flex gap-1 items-center">
                                    <small className="font-semibold">
                                        {item.lastMessageDate}
                                    </small>
                                    {item.messageCnt > 0 && (
                                        <Badge className="bg-primary" />
                                    )}
                                </div>
                            </div>
                        ))}
                </div>
            </ScrollBar>
            <NewChat updateChatRoomList={updateChatRoomList}  />
        </div>
    )
}

export default ChatList
