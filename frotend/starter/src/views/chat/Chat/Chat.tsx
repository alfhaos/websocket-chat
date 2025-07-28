import Card from '@/components/ui/Card'
import ChatSidebar from './components/ChatSidebar'
import ChatBody from './components/ChatBody'
import ContactInfoDrawer from './components/ContactInfoDrawer'
import {useEffect, useState} from "react";
import {useSessionUser} from "@/store/authStore";
import Cookies from "js-cookie";

const Chat = () => {
    const [messages, setMessages] = useState<string[]>([]);
    const [socket, setSocket] = useState<WebSocket | null>(null);
    const userName = Cookies.get('userName')
    useEffect(() => {
        // Create WebSocket connection
        const ws = new WebSocket('ws://localhost:8080/chat?userName='+userName); // Replace with your backend WebSocket URL
        setSocket(ws as WebSocket | null); // Explicitly cast to WebSocket | null

        // Event: Connection opened
        ws.onopen = () => {
            console.log('WebSocket connected');
            // ws.send('Hello Server!'); // Example message to the server
        };

        // Event: Message received
        ws.onmessage = (event) => {
            console.log('Message from server:', event.data);
            setMessages((prev) => [...prev, event.data]);
        };

        // Event: Error occurred
        ws.onerror = (error) => {
            console.error('WebSocket error:', error);
        };

        // Event: Connection closed
        ws.onclose = () => {
            console.log('WebSocket disconnected');
        };

        // Cleanup on component unmount
        return () => {
            ws.close();
        };
    }, []);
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
