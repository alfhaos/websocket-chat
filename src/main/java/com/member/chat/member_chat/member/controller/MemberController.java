package com.member.chat.member_chat.member.controller;

import com.member.chat.member_chat.common.util.CommonResponse;
import com.member.chat.member_chat.common.util.RedisUtil;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.request.MemberSigninRecord;
import com.member.chat.member_chat.member.service.MemberService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpRequest;
import org.springframework.web.bind.annotation.*;

import static com.member.chat.member_chat.common.util.CommonResponseUtil.failure;
import static com.member.chat.member_chat.common.util.CommonResponseUtil.success;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auths")
public class MemberController {

    private final MemberService memberService;
    private final RedisUtil redisUtil;


    @PostMapping("/signin")
    public CommonResponse signin(
            @RequestBody MemberSigninRecord param,
            HttpServletRequest request) {
        MemberDto memberDto = null;
        try{
            memberDto = memberService.selectMemberInfo(param);
            redisUtil.saveToRedis(redisUtil.getKey(request), String.valueOf(memberDto.getName()));
        } catch (Exception e) {
            e.printStackTrace();
            return failure();
        }
        return success(memberDto);
    }
}
