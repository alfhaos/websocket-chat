구성 요소
프론트: react, typescript, vite, tailwindcss (시작 명령어 : npm rum dev)

웹소켓 서버:

사용자 간 실시간 메시지 전송.
연결 관리 및 메시지 처리.
Redis: 사용자가 채팅방 목록을 띄우면 구독을 통해 사용자의 소켓 세션을 관리함(redis 구독을 통해 사용자에게 오는 메세지를 실시간으로 출력 및 구현)

메시지 브로커 역할 (Pub/Sub).
메시지 저장소 (옵션, Redis Streams 또는 다른 데이터베이스).
데이터베이스 (필요 시):

채팅 기록 영구 저장 (MySQL, MongoDB 등).
클라이언트:
웹소켓을 통해 서버와 실시간 통신.


1. 개인간 채팅 기능 구현
    - 웹 소켓을 통해 채팅 전송
         - A -> (통신 소켓 A) -> 서버 -> (통신 소켓 B) -> B
      - 채팅전달 및 redis 에 넣음
      - redis sub을 통해 받은 데이터를 db에 저장
        - 개인간 채팅 메세지 포맷 
        ws://localhost:8080/chat?userName=sender
        {
           "type": "PRIVATE",
           "sender": "sender",
           "target": "target",
           "message": "안녕! 잘 지내?"
         }

2. 개인간 채팅 기능 구현 시 알림, 읽음 처리
    - 상대가 해당 채팅방을 활성화(소켓 연결 or redis 구독) 하고있는 상태면 모두 읽음 처리
3. 단체 채팅 구현
   - 단채 채팅 메세지 포맷 
   {
     "type": "group",
     "sender": "user123",
     "roomId": "room567",
     "message": "안녕하세요, 여러분!"
   }

4. 입장, 퇴장 알림 처리

http://localhost:8080/profile/AB.png
-> 사용자 프로필 경로 예시
