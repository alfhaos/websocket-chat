# WebSocket 실시간 채팅

1:1·그룹 채팅을 구현한 개인 프로젝트입니다. 메시지를 PostgreSQL에 기록한 뒤 Redis Pub/Sub으로 이벤트를 전달하고, 서버가 채팅방에 연결된 WebSocket 세션에 메시지를 보냅니다.

[대표 시나리오](#1-대표-시나리오) · [핵심 설계와 검증](#3-핵심-설계와-검증) · [실행 및 테스트](#4-실행-및-테스트)

## 1. 대표 시나리오

1. **채팅방 접속** — 두 브라우저에서 테스트 회원으로 접속해 같은 채팅방을 엽니다.

2. **메시지 전송** — 한쪽에서 메시지를 보내면 다른 쪽 화면에 표시됩니다.

3. **기록 조회** — `GET /api/chat/chatLog/{id}`에서 저장된 메시지를 확인합니다.

### 실제 실행 화면

| 기능 | 데모 |
| --- | --- |
| 1:1 채팅 | ![1:1 채팅 데모](https://github.com/user-attachments/assets/a75d79fe-aa4e-4523-8591-f5e8f60d1f43) |
| 알림·읽음 | ![알림과 읽음 데모](https://github.com/user-attachments/assets/2acd9842-02ab-42b3-ba8b-3156621015b6) |
| 그룹 방 생성 | ![그룹 채팅방 생성 데모](https://github.com/user-attachments/assets/31fd6fc7-a1ac-4b1c-a187-afadf2133d62) |
| 그룹 채팅 | ![그룹 채팅 데모](https://github.com/user-attachments/assets/bea4693c-fb56-447f-9c70-d81289187356) |

## 2. 구조와 처리 흐름

![아키텍처 구성도](portfolio-architecture.png)

기술 아이콘 출처 [Devicon](https://github.com/devicons/devicon)

1. **연결 등록** — `WebSocketHandler`가 사용자와 가입한 채팅방을 조회합니다. 각 방의 Redis 채널에 리스너를 등록하고, 로컬 세션 매니저에 방별 WebSocket 연결을 저장합니다.

2. **저장과 발행** — 메시지를 받으면 `CommandFactory`가 `ReceiveChatCommand`를 선택합니다. 이 명령은 채팅 로그를 PostgreSQL에 저장한 뒤 `RedisPublisher`를 통해 방 ID 채널로 발행합니다.

3. **실시간 전달** — `RedisConfig`가 `*` 패턴으로 등록한 `RedisMessageSubscriber`가 이벤트를 받아 방 ID로 로컬 세션을 찾고, 열린 WebSocket 연결에 전달합니다.

**기술 스택**

| 구분 | 기술 |
| --- | --- |
| 백엔드 | Java 23, Spring Boot 3.4.1, Spring WebSocket, Spring Data JPA, Gradle |
| 데이터·메시징 | PostgreSQL, Redis Pub/Sub |
| 프런트엔드 | React 18, TypeScript, Tailwind CSS, Vite |
| 테스트 | JUnit 5, Spring Boot Test |

프런트엔드는 유료 템플릿을 활용했습니다.

## 3. 핵심 설계와 검증

### 메시지 저장과 실시간 전달

메시지 이력은 PostgreSQL에 저장하고 실시간 이벤트는 채팅방 ID를 Redis 채널로 사용해 발행합니다. [Redis 구독 설정](src/main/java/com/member/chat/member_chat/common/config/RedisConfig.java)에서 등록한 구독자가 이벤트를 받으면, 방별로 등록된 로컬 WebSocket 세션을 찾아 전달합니다.

[WebSocketHandler.java](src/main/java/com/member/chat/member_chat/common/config/WebSocketHandler.java)는 연결한 회원의 채팅방을 조회하고 [WebSocketSessionManager.java](src/main/java/com/member/chat/member_chat/common/config/WebSocketSessionManager.java)에 방별 연결을 등록합니다. 방별 리스너 등록과 별도로, Redis 이벤트가 도착하면 [RedisMessageSubscriber.java](src/main/java/com/member/chat/member_chat/common/RedisMessageSubscriber.java)가 해당 방의 로컬 세션을 찾아 열린 연결에 전달합니다.

접속 중인 세션을 대상으로 실시간 전달하고, 저장된 메시지는 채팅 기록 API에서 조회할 수 있습니다.

[채팅 서비스 테스트](src/test/java/com/member/chat/member_chat/chat/service/ChatServiceImplTest.java)에는 방 생성·기록 조회·Redis 연결 확인이 들어 있습니다.

### 메시지 유형별 처리 분리

핸들러가 WebSocket 메시지를 `CommonMsgDto`로 읽고 [CommandFactory.java](src/main/java/com/member/chat/member_chat/chat/command/CommandFactory.java)에서 메시지 유형에 맞는 명령을 선택합니다. 송신 경로의 [ReceiveChatCommand.java](src/main/java/com/member/chat/member_chat/chat/command/ReceiveChatCommand.java)는 채팅 로그 저장과 채널 발행을 처리합니다.

1:1 채팅은 방에 등록된 세션 수를 기준으로 읽음 표시를 계산하고, 알림은 별도의 API로 조회합니다.

## 4. 실행 및 테스트

1. JDK 23, Docker Compose, Node.js/npm을 준비합니다.

2. 저장소 루트에서 PostgreSQL과 Redis를 시작한 뒤 백엔드를 실행합니다.

   ```bash
   docker compose up -d
   ./gradlew bootRun
   ```

3. 별도 터미널에서 프런트엔드를 실행합니다.

   ```bash
   cd frotend/starter
   npm ci
   npm run dev
   ```

4. 개발 서버가 표시한 URL에서 화면을 엽니다. Vite의 `/api` 프록시는 `http://localhost:8080`을 사용합니다. 로그인과 대화를 확인하려면 DB에 로컬 테스트 회원이 있어야 합니다. [백엔드 설정](src/main/resources/application.yml)

Windows PowerShell에서는 `.\gradlew.bat bootRun`을 사용합니다.

로컬 의존성과 설정을 준비한 뒤 `./gradlew test`로 테스트를 실행합니다. Windows에서는 `.\gradlew.bat test`를 사용합니다.

- [ChatServiceImplTest.java](src/test/java/com/member/chat/member_chat/chat/service/ChatServiceImplTest.java)에 채팅방 생성·조회, 메시지 조회, 알림, Redis 연결 확인 시나리오가 있습니다. 테스트는 로컬 DB·Redis 및 일부 샘플 데이터에 의존합니다.
- WebSocket 연결은 회원명을 바탕으로 사용자를 찾는 로컬 데모 방식입니다. 방별 연결 상태와 읽음 판단은 서버 프로세스가 보유한 세션을 기준으로 합니다.

## 5. 상세 자료

### API

| 방식 | 경로 | 용도 |
| --- | --- | --- |
| WebSocket | `/chat` | 채팅 연결과 이벤트 송수신 |
| POST | `/api/signin` | 로그인 |
| GET | `/api/chat/chatRoomList` | 채팅방 목록 |
| GET | `/api/chat/chatLog/{id}` | 채팅방 메시지 기록 |
| POST | `/api/chat/createNewChatRoom` | 그룹 채팅방 생성 |
| GET | `/api/chat/notification/list` | 알림 조회 |

<details>
<summary>기존 전체 구성도와 메시지 흐름도</summary>

![기존 전체 구성도](https://github.com/user-attachments/assets/effa30e4-96f1-45cb-a8d0-9f3088246c6c)
![기존 WebSocket 메시지 흐름도](https://github.com/user-attachments/assets/92930959-ea3a-4ad2-9fbd-05b82ff63e97)

</details>

<details>
<summary>기존 ERD</summary>

![채팅 서비스 ERD](https://github.com/user-attachments/assets/6b049176-83d9-4f50-b50f-7def82fd4df9)

</details>
