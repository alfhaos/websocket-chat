웹소켓을 활용한 채팅 기능 구현 프로젝트 입니다.
[사용 기술]
- Frontend
    - React, typescript, tailwind
    - 프론트는 유로로 구매한 템플릿을 활용했습니다.
- Backend
    - Spring Boot, DATA JPA, Redis, JUnit 5
    - Redis: 사용자가 채팅방 목록을 띄우면 구독을 통해 사용자의 소켓 세션을 관리함(redis 구독을 통해 사용자에게 오는 메세지를 실시간으로 출력 및 구현)
        - 메시지 브로커 역할 (Pub/Sub).
    - Junit5: 단위 테스트 실행
    - DATA JPA : NATIVE QUERY, JPQL 활용
- DataBase
    - Postgresql

[ERD]
<img width="1578" height="956" alt="erd 캡처" src="https://github.com/user-attachments/assets/6b049176-83d9-4f50-b50f-7def82fd4df9" />

[전체 구상도 / 흐름도]
<img width="1756" height="1004" alt="image" src="https://github.com/user-attachments/assets/effa30e4-96f1-45cb-a8d0-9f3088246c6c" />
<img width="1708" height="1008" alt="image" src="https://github.com/user-attachments/assets/92930959-ea3a-4ad2-9fbd-05b82ff63e97" />
1. 사용자가 접속하면 웹소켓을 생성하고 서버와 소켓 연결을 시도합니다.
2. 서버는 클라이언트로부터 연결 요청을 수락한 뒤, 소켓 세션 매니저에 해당 세션을 등록 및 관리합니다.
3. 웹소켓 연결이 완료되면, 서버는 Redis Pub/Sub을 통해 사용자가 속한 채팅방 목록을 구독합니다.
4. 구독된 채팅방에서 발생하는 메시지는 소켓 세션 매니저를 통해 해당 세션들에게 전달됩니다.
5. 알림, 메시지 송수신, 읽음 처리 등의 기능은 커맨드 패턴을 활용한 서비스 로직으로 구현하여 기능을 수행합니다.
6. 사용자가 작성한 메시지는 실시간으로 화면에 출력 됩니다.


[구현 목표]
1. 개인간 채팅 기능 구현
    - 웹 소켓을 통해 채팅 전송
    - 개인간 채팅 메세지 포맷 예시
        {
           "type": "PRIVATE",
           "sender": "sender",
           "target": "target",
           "message": "안녕! 잘 지내?"
         }

2. 개인간 채팅 기능 구현 시 알림, 읽음 처리
    - 상대가 해당 채팅방을 활성화(세션 매니저를 활용하여 확인) 상태면 모두 읽음 처리
    - 알림 기능 구현
      - 메세지를 보냈을떄 상대방이 세션에 연결이 되어있지 않다면 알림 테이블에 저장
        - 이후 상대방이 로그인했을때 알림 테이블을 조회하여 알림을 띄움
3. 단체 채팅 구현
   - 단채 채팅 메세지 포맷 
   {
     "type": "group",
     "sender": "user123",
     "roomId": "room567",
     "message": "안녕하세요, 여러분!"
   }

[문제상황]
  - 로컬에서 프로젝트를 진행시 Redis 채널 구독을 클라이언트(브라우저) 단위로 관리하는 방법을 찾기 어려웠습니다.

[해결방안]
  - 서버 측에 SessionManager를 구현하여, 메시지가 수신되면 SessionManager에 등록된 웹소켓 세션을 확인하고,
해당 채널을 구독 중인 웹소켓을 통해 메시지를 전달하는 방식으로 구조를 구현하였습니다.
