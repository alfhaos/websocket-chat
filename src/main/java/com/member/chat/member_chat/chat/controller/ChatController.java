package com.member.chat.member_chat.chat.controller;

import com.member.chat.member_chat.chat.command.CommandFactory;
import com.member.chat.member_chat.chat.command.WebSocketCommand;
import com.member.chat.member_chat.chat.model.constants.CHAT_TYPE;
import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.*;
import com.member.chat.member_chat.chat.service.ChatService;
import com.member.chat.member_chat.common.config.WebSocketSessionManager;
import com.member.chat.member_chat.common.util.CommonResponse;
import com.member.chat.member_chat.common.util.RedisUtil;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.member.chat.member_chat.util.MyLogger.log;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {


    private final ChatService chatService;
    private final MemberService memberService;
    private final RedisUtil redisUtil;
    private final CommandFactory commandFactory;
    private final WebSocketSessionManager sessionManager;

    // 채팅내역 조회
    @GetMapping("/chatLog/{id}")
    public CommonResponse<List<ChatLogDto>> selectChatLog(
            HttpServletRequest request
            ,@PathVariable String id) {

        String userName = redisUtil.getFromRedis(redisUtil.getKey(request));
        MemberDto memberDto = memberService.selectMemberByName(userName);

        // 읽음 처리
        chatService.updateReadCntChatLog(memberDto, id);

        // 채팅 내역 조회
        List<ChatLogDto> result = chatService.selectChatLog(id, memberDto);
        ChatRoomDto chatRoomDto = chatService.selectChatRoomById(id);
        // 웹소켓을 통해 실시간 읽음 처리
        try {

            Map<String, List<WebSocketSession>> chatRoomSessions = sessionManager.getChatRoomSessions();

            // 개인간 대화일 경우
            if(chatRoomDto.getChatType().equals(CHAT_TYPE.PRIVATE)) {
                MemberDto targetDto = chatService.selectTargetInfo(id, memberDto.getId());
                List<WebSocketSession> sessions = chatRoomSessions.get(id);
                WebSocketSession targetSession = null;
                for (WebSocketSession session : sessions) {
                    Member member = (Member) session.getAttributes().get(session.getId());
                    // 발신자가 아닐 경우 상대방에게 읽음 처리 웹 소켓 전달
                    if(!member.getId().equals(memberDto.getId())) {
                        targetSession = session;
                    }
                }
                // 상대방이 접속 중일 경우 읽음 처리 명령어 전송
                if(targetSession != null) {

                    ChatMessageDto messageDto = new ChatMessageDto();
                    messageDto.setCommandType(COMMAND_CHAT_TYPE.READCHAT.getValue());
                    messageDto.setChatRoomId(Long.parseLong(id));
                    messageDto.setTarget(targetDto.getName());
                    messageDto.setSender(memberDto.getName());
                    messageDto.setMessage(COMMAND_CHAT_TYPE.READCHAT.getMessage());

                    sendMessageToSession(targetSession, messageDto);

                }
            } else {
                //그룹 대화일 경우
                List<WebSocketSession> sessions = chatRoomSessions.get(String.valueOf(chatRoomDto.getRoomId()));
                for (WebSocketSession session : sessions) {
                    Member member = (Member) session.getAttributes().get(session.getId());
                    // 발신자가 아닐 경우 상대방에게 읽음 처리 웹 소켓 전달
                    if(!member.getId().equals(memberDto.getId())) {

                        ChatMessageDto messageDto = new ChatMessageDto();
                        messageDto.setCommandType(COMMAND_CHAT_TYPE.READCHAT.getValue());
                        messageDto.setChatRoomId(Long.parseLong(id));
                        messageDto.setSender(memberDto.getName());
                        messageDto.setMessage(COMMAND_CHAT_TYPE.READCHAT.getMessage());

                        sendMessageToSession(session, messageDto);
                    }
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
            log(e.getMessage());
        }

        return new CommonResponse<>(result);
    }


    // 채팅내역 목록 조회
    @GetMapping("/chatRoomList")
    public CommonResponse<List<ChatRoomDto>> selectChatRoomList(
            HttpServletRequest request,
            @RequestParam String type
    ) {
        MemberDto member = memberService.selectMemberByName(redisUtil.getFromRedis(redisUtil.getKey(request)));
        CHAT_TYPE chatType = type.equals("personal") ? CHAT_TYPE.PRIVATE : CHAT_TYPE.GROUP;
        List<ChatRoomDto> list = chatService.selectChatRoomList(member,chatType);
        return new CommonResponse<>(list);
    }
    // 새 채팅을 위한 채팅방 목록 조회(현재 사용자랑 채팅을 진행하지 않은 사용자 목록 출력)
    @GetMapping("/newChatList")
    public CommonResponse<List<NewChatListDto>> selectNewChatList(
            HttpServletRequest request
    ) {
        MemberDto member = memberService.selectMemberByName(redisUtil.getFromRedis(redisUtil.getKey(request)));

        List<NewChatListDto> list = chatService.selectNewChatList(member);
        return new CommonResponse<>(list);
    }
    // 새 채팅을 위한 채팅방 목록 조회(현재 사용자랑 채팅을 진행하지 않은 사용자 목록 출력)
    @PostMapping("/createNewChatRoom")
    public CommonResponse<List<ChatRoomDto>> createNewChatRoom(
            HttpServletRequest request,
         @RequestBody Map<String, List<String>> payload
    ) {
        // JSON 데이터에서 "ids" 키에 해당하는 값 추출
        List<String> memberIds = payload.get("ids");
        MemberDto member = memberService.selectMemberByName(redisUtil.getFromRedis(redisUtil.getKey(request)));

        List<ChatRoomDto> list = chatService.createNewChatRoom(member, memberIds);
        return new CommonResponse<>(list);
    }

    @GetMapping("/notification/count")
    public CommonResponse<Integer> countNotification(
            HttpServletRequest request
    ) {
        MemberDto member = memberService.selectMemberByName(redisUtil.getFromRedis(redisUtil.getKey(request)));

        int result  = chatService.countNotification(member.getId());
        return new CommonResponse<>(result);
    }

    @GetMapping("/notification/list")
    public CommonResponse<List<NotificationDto>> SelectNotificationList(
            HttpServletRequest request
    ) {
        MemberDto member = memberService.selectMemberByName(redisUtil.getFromRedis(redisUtil.getKey(request)));

        List<NotificationDto> result  = chatService.SelectNotificationList(member);
        return new CommonResponse<>(result);
    }


    private void sendMessageToSession(WebSocketSession session, ChatMessageDto messageDto) throws IOException {
        if (session.isOpen()) {
            WebSocketCommand command = commandFactory.getCommand(COMMAND_CHAT_TYPE.READCHAT.getValue());

            CommonMsgDto commonMsgDto = new CommonMsgDto(COMMAND_CHAT_TYPE.READCHAT, messageDto);
            command.execute(session, commonMsgDto);
        }
    }
}
