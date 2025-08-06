import SideNav from '@/components/template/SideNav'
import Header from '@/components/template/Header'
import SideNavToggle from '@/components/template/SideNavToggle'
import MobileNav from '@/components/template/MobileNav'
import UserProfileDropdown from '@/components//template/UserProfileDropdown'
import LayoutBase from '@/components//template/LayoutBase'
import useResponsive from '@/utils/hooks/useResponsive'
import {LAYOUT_COLLAPSIBLE_SIDE} from '@/constants/theme.constant'
import type {CommonProps} from '@/@types/common'
import _Notification from "@/components/template/Notification";
import {createContext, useContext, useEffect, useState} from "react";
import Cookies from "js-cookie";
import EventEmitter from "events";

const WebSocketEventEmitter = new EventEmitter();
// WebSocketContext 생성
const WebSocketContext = createContext<WebSocket | null>(null);

// WebSocketContext를 사용하는 커스텀 훅
export const useWebSocket = () => useContext(WebSocketContext);

// WebSocket 이벤트를 사용하는 커스텀 훅
export const useWebSocketEvents = () => WebSocketEventEmitter;
const CollapsibleSide = ({ children }: CommonProps) => {
    const { larger, smaller } = useResponsive()
    const userName = Cookies.get('userName')
    const [socket, setSocket] = useState<WebSocket | null>(null);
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
             WebSocketEventEmitter.emit('message', event.data); // 메시지 브로드캐스트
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
            console.log('웹소켓 종료');
            ws.close();
        };
    }, []);
    return (
                <WebSocketContext.Provider value={socket}>
                <LayoutBase
                    type={LAYOUT_COLLAPSIBLE_SIDE}
                    className="app-layout-collapsible-side flex flex-auto flex-col"
                >
                    <div className="flex flex-auto min-w-0">
                        {larger.lg && <SideNav />}
                        <div className="flex flex-col flex-auto min-h-screen min-w-0 relative w-full">
                            <Header
                                className="shadow dark:shadow-2xl"
                                headerStart={
                                    <>
                                        {smaller.lg && <MobileNav />}
                                        {larger.lg && <SideNavToggle />}
                                    </>
                                }
                                headerEnd={
                                    <>
                                        {/*<NotificationToggle className={"header-action-item header-action-item-hoverable"} dot={true}/>*/}
                                        <_Notification className={"header-action-item header-action-item-hoverable"} />
                                        <UserProfileDropdown hoverable={false} />
                                    </>
                                }
                            />
                            <div className="h-full flex flex-auto flex-col">
                                {children}
                            </div>
                        </div>
                    </div>
                </LayoutBase>
                            </WebSocketContext.Provider>
    )
}

export default CollapsibleSide
