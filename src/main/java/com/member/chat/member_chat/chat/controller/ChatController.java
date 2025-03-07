package com.member.chat.member_chat.chat.controller;

import com.member.chat.member_chat.chat.command.CommandFactory;
import com.member.chat.member_chat.chat.command.WebSocketCommand;
import com.member.chat.member_chat.chat.model.constants.COMMAND_CHAT_TYPE;
import com.member.chat.member_chat.chat.model.dto.ChatLogDto;
import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.model.dto.ChatRoomDto;
import com.member.chat.member_chat.chat.service.ChatService;
import com.member.chat.member_chat.common.config.WebSocketSessionManager;
import com.member.chat.member_chat.common.util.CommonResponse;
import com.member.chat.member_chat.common.util.RedisUtil;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;

import static com.member.chat.member_chat.util.MyLogger.log;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {


    private final ChatService chatService;
    private final MemberService memberService;
    private final RedisUtil redisUtil;
    private final CommandFactory commandFactory;
    private final WebSocketSessionManager clients;

    // 채팅내역 조회
    @GetMapping("/chatLog")
    public CommonResponse selectChatLog(
            HttpServletRequest request
            ,@RequestParam String roomId) {

        String userName = redisUtil.getFromRedis(redisUtil.getKey(request));
        MemberDto memberDto = memberService.selectMemberByName(userName);

        // 읽음 처리
        chatService.updateReadCntChatLog(memberDto, roomId);

        // 채팅 내역 조회
        List<ChatLogDto> result = chatService.selectChatLog(roomId);

        // 웹소켓을 통해 실시간 읽음 처리
        try {
            MemberDto targetDto = chatService.selectTargetInfo(roomId, memberDto.getId());

            WebSocketSession session = clients.getSession(targetDto.getName());

            WebSocketCommand command = commandFactory.getCommand(COMMAND_CHAT_TYPE.READCHAT.getValue());

            ChatMessageDto messageDto = new ChatMessageDto();
            messageDto.setCommandType(COMMAND_CHAT_TYPE.READCHAT.getValue());
            messageDto.setChatRoomId(Long.parseLong(roomId));
            messageDto.setTarget(targetDto.getName());
            messageDto.setSender(memberDto.getName());
            messageDto.setMessage(COMMAND_CHAT_TYPE.READCHAT.getMessage());
            command.execute(session, messageDto);

        } catch (Exception e) {
            log(e.getMessage());
        }

        return new CommonResponse<>(result);
    }


    // 채팅내역 목록 조회
    @GetMapping("/chatRoomList")
    public CommonResponse<List<ChatRoomDto>> selectChatRoomList(
            HttpServletRequest request
    ) {
        MemberDto member = memberService.selectMemberByName(redisUtil.getFromRedis(redisUtil.getKey(request)));

        List<ChatRoomDto> list = chatService.selectChatRoomList(member);
        return new CommonResponse<>(list);
    }
}
