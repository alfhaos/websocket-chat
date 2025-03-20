import Avatar from '@/components/ui/Avatar'
import Attachment from './Attachment'
import classNames from '@/utils/classNames'
import type { ReactNode } from 'react'

export type MessageProps = {
    id: string
    sender: {
        id: string
        name: string
        avatarImageUrl?: string
    }
    message?: string | ReactNode
    createDate?: string
    showAvatar?: boolean
    myMessage?: boolean
    avatarGap?: boolean
    bubbleClass?: string
    customRenderer?: () => string | ReactNode
    customAction?: () => string | ReactNode
}

const Message = (props: MessageProps) => {
    const {
        attachments,
        message,
        showAvatar = true,
        avatarGap,
        myMessage,
        sender,
        type,
        customRenderer,
        customAction,
        bubbleClass,
    } = props

    return (
        <>
            {type === 'divider' ? (
                <></>
            ) : (
                <div
                    className={classNames('flex', myMessage && 'justify-end')}
                >
                    <div className="flex flex-col">
                        <div
                            className={classNames(
                                'inline-flex items-end gap-2',
                                myMessage && 'justify-end flex-row-reverse',
                            )}
                        >
                            {showAvatar && (
                                <div className={classNames('w-[35px]')}>
                                    {avatarGap && (
                                        <Avatar
                                            src={sender.profile}
                                            size={35}
                                        />
                                    )}
                                </div>
                            )}
                            <div
                                className={classNames(
                                    'bubble flex flex-col justify-center h-full max-w-[750px] rounded-xl px-5 py-2.5 bg-gray-100 dark:bg-gray-700 prose text-sm text-gray-900 dark:text-gray-100',
                                    bubbleClass,
                                )}
                            >
                                {customRenderer ? (
                                    customRenderer()
                                ) : (
                                    <>
                                        {attachments &&
                                            attachments?.length > 0 && (
                                                <Attachment
                                                    attachments={attachments}
                                                />
                                            )}
                                        {message}
                                    </>
                                )}
                            </div>
                        </div>
                        {customAction && (
                            <div>
                                <div
                                    className={classNames(
                                        'flex items-end gap-2',
                                        myMessage && ' flex-row-reverse',
                                    )}
                                >
                                    {showAvatar && avatarGap && (
                                        <div
                                            className={classNames('w-[35px]')}
                                        ></div>
                                    )}
                                    {customAction()}
                                </div>
                            </div>
                        )}
                    </div>
                </div>
            )}
        </>
    )
}

export default Message
