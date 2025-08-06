import Card from '@/components/ui/Card'
import ChatSidebar from './components/ChatSidebar'
import ChatBody from './components/ChatBody'
import ContactInfoDrawer from './components/ContactInfoDrawer'
import {createContext, useContext, useEffect, useState} from "react";
import {useSessionUser} from "@/store/authStore";
import Cookies from "js-cookie";


const Chat = () => {
    const [messages, setMessages] = useState<string[]>([]);
    const userName = Cookies.get('userName')
    return (
        <>
            <Card className="h-full border-0" bodyClass="h-full flex flex-col">
                <div className="flex flex-auto h-full gap-8">
                    <ChatSidebar />
                    <ChatBody />
                </div>
            </Card>
            <ContactInfoDrawer />
        </>
    )
}

export default Chat
