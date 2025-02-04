package com.member.chat.member_chat.chat.controller;

import com.member.chat.member_chat.chat.service.ChatService;
import com.member.chat.member_chat.common.util.CommonResponse;
import com.member.chat.member_chat.common.util.RedisUtil;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.member.chat.member_chat.common.util.CommonResponseUtil.success;

@RestController
@RequiredArgsConstructor
public class ChatController {


    private final ChatService chatService;
    private final RedisUtil redisUtil;


    // 채팅내역 조회
    @GetMapping("/chatLog")
    public CommonResponse selectChatLog() {


        return null;
    }


    // 채팅내역 목록 조회
    @GetMapping("/chatRoomList")
    public CommonResponse selectChatRoomList(HttpServletRequest request) {

        return success(chatService.selectChatRoomList(redisUtil.getFromRedis(redisUtil.getKey(request))));
    }
}
