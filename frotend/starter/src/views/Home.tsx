import {useEffect, useState} from "react";


const Home = () => {
        const [messages, setMessages] = useState<string[]>([]);
        const [socket, setSocket] = useState<WebSocket | null>(null);

        useEffect(() => {
            // Create WebSocket connection
            const ws = new WebSocket('ws://localhost:8080/chat'); // Replace with your backend WebSocket URL
            setSocket(ws as WebSocket | null); // Explicitly cast to WebSocket | null

            // Event: Connection opened
            ws.onopen = () => {
                console.log('WebSocket connected');
                ws.send('Hello Server!'); // Example message to the server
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
    return <div><h1>하이</h1>Home</div>
}

export default Home
