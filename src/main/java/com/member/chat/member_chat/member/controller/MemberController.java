package com.member.chat.member_chat.member.controller;

import com.member.chat.member_chat.common.util.CommonResponse;
import com.member.chat.member_chat.common.util.RedisUtil;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.request.MemberSigninRecord;
import com.member.chat.member_chat.member.service.MemberService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpRequest;
import org.springframework.web.bind.annotation.*;

import static com.member.chat.member_chat.common.util.CommonResponseUtil.failure;
import static com.member.chat.member_chat.common.util.CommonResponseUtil.success;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class MemberController {

    private final MemberService memberService;
    private final RedisUtil redisUtil;


    @PostMapping("/signin")
    public CommonResponse signin(
            @RequestBody MemberSigninRecord param,
            HttpServletRequest request,
            HttpServletResponse response) {
        MemberDto memberDto = null;
        try{
            memberDto = memberService.selectMemberInfo(param);
            // 쿠키 생성
            Cookie userCookie = new Cookie("userName", memberDto.getName());
            userCookie.setPath("/");    // 쿠키의 유효 경로 설정
            userCookie.setMaxAge(60 * 60 * 24); // 쿠키 유효 기간 (1일)

            // 응답에 쿠키 추가
            response.addCookie(userCookie);

            redisUtil.saveToRedis(redisUtil.getKey(request), String.valueOf(memberDto.getName()));
        } catch (Exception e) {
            e.printStackTrace();
            return failure();
        }
        return success(memberDto);
    }
}
