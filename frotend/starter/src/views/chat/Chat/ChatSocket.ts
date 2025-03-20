class ChatSocket {
      webSocket:  WebSocket | null = null;
  constructor(userName: string) {
    this.webSocket = new WebSocket(`ws://localhost:8080/chat?userName=${userName}`) as WebSocket;

    // 웹소켓 연결
    this.webSocket.onopen = function () {
      console.log('웹소켓 연결 ^_^');
    };
    // 웹소켓 종료
    this.webSocket.onclose = error => {
      console.log('종료~', error);
    };
    // 웹 소켓 에러
    this.webSocket.onerror = function (error) {
      console.log('웹 소켓 에러', error);
    };

    // 웹소켓으로부터 메시지를 받았을 때 실행되는 함수
    this.webSocket.onmessage = event => {
      const data = JSON.parse(event.data);
      // setMessage((prev) => [...prev, data]);
      console.log(data)
      // console.log("온메세지에서 실시간 메세지 받았읍니다.", data)
    };
  }
  close() {
    this.webSocket?.close();
  }

  sendMessage(message) {
    this.webSocket?.send(JSON.stringify(message));
  }
}

export default ChatSocket