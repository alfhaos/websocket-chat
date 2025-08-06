import {forwardRef, useState, useRef, useEffect} from 'react'
import Button from '@/components/ui/Button'
import Upload from '@/components/ui/Upload'
import hooks from '@/components/ui/hooks'
import { TbPhotoPlus, TbArrowRight } from 'react-icons/tb'
import type { KeyboardEvent } from 'react'
import {useChatStore} from "@/views/chat/Chat/store/chatStore";
import socketMsgConvter from "@/views/chat/Chat/hooks/socketMsgConvter";
import {useWebSocket} from "@/components/layouts/PostLoginLayout/components/CollapsibleSide";
import { commonFormatMessage } from "@/utils/commonSocketMessageFormat"; // 추가된 import
export type ChatInputProps = {
    placeholder?: string
    onInputChange?: (payload: { value: string; attachments: File[] }) => void
}

const { useMergeRef } = hooks

const ChatInput = forwardRef<HTMLInputElement, ChatInputProps>((props, ref) => {
    const [attachments, setAttachments] = useState<File[]>([])
    // 현재 채팅방 정보
    const selectedChat = useChatStore((state) => state.selectedChat)
    const { placeholder, onInputChange } = props

    const inputRef = useRef<HTMLInputElement>(null)
    const socket = useWebSocket();

    useEffect(() => {
        if (socket) {
            const logWebSocketState = () => {
                // 0: CONNECTING - 연결이 아직 열리지 않은 상태.
                // 1: OPEN - 연결이 열려 있고 통신이 가능한 상태.
                // 2: CLOSING - 연결이 닫히는 중인 상태.
                // 3: CLOSED - 연결이 닫힌 상태.
                const stateMap = {
                    0: 'CONNECTING',
                    1: 'OPEN',
                    2: 'CLOSING',
                    3: 'CLOSED',
                };
                console.log('WebSocket State:', stateMap[socket.readyState]);
            };
            // 주기적으로 상태를 확인
            const interval = setInterval(logWebSocketState, 1000);

            // 컴포넌트 언마운트 시 정리
            return () => clearInterval(interval);
        }
    }, [socket]);

    const handleInputClear = () => {
        if (inputRef.current) {
            inputRef.current.value = ''
        }
        setAttachments([])
    }

    const handleChange = () => {
        if (inputRef.current?.value) {
            onInputChange?.({
                value: inputRef.current?.value || '',
                attachments,
            })
            handleInputClear()
        }
    }

    const handleKeyDown = (event: KeyboardEvent<HTMLInputElement>) => {
        if (event.key === 'Enter') {
            if (socket && socket.readyState === WebSocket.OPEN) {
                const message = socketMsgConvter({
                    chatInfo: selectedChat,
                    msgData: inputRef.current?.value || '',
                });

                let result = commonFormatMessage("RECEIVE", message);
                // 메시지를 JSON 문자열로 변환하여 전송
                socket.send(JSON.stringify(result));
                handleInputClear();
            } else {
                console.error('WebSocket is not connected');
            }
        }
    }

    return (
        <div className="border-2 border-gray-200 dark:border-gray-700 rounded-xl min-h-[50px] px-3 flex flex-col">
            {attachments.length > 0 && (
                <Upload
                    fileList={attachments}
                    fileListClass="flex gap-4"
                    fileItemClass="flex gap-8"
                    onFileRemove={setAttachments}
                >
                    <></>
                </Upload>
            )}
            <div className="flex items-center gap-2 w-full h-[50px]">
                <Upload
                    fileList={attachments}
                    showList={false}
                    onChange={setAttachments}
                >
                    <button
                        className="text-xl heading-text hover:text-primary px-1 py-2"
                        type="button"
                    >
                        <TbPhotoPlus />
                    </button>
                </Upload>
                <input
                    ref={useMergeRef(inputRef, ref)}
                    className="flex-1 h-full placeholder:text-gray-400 bg-transparent focus:outline-none heading-text"
                    placeholder={placeholder}
                    onKeyDown={handleKeyDown}
                />
                <Button
                    size="xs"
                    shape="circle"
                    variant="solid"
                    icon={<TbArrowRight />}
                    onClick={handleChange}
                />
            </div>
        </div>
    )
})

ChatInput.displayName = 'ChatInput'

export default ChatInput
