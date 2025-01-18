package com.member.chat.member_chat.member.controller;

import com.member.chat.member_chat.common.util.CommonResponse;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.request.MemberSigninRecord;
import com.member.chat.member_chat.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import static com.member.chat.member_chat.common.util.CommonResponseUtil.failure;
import static com.member.chat.member_chat.common.util.CommonResponseUtil.success;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auths")
public class MemberController {

    private final MemberService memberService;

    @PostMapping("/signin")
    public CommonResponse signin(
            @RequestBody MemberSigninRecord request) {
        MemberDto memberDto = null;
        try{
            memberDto = memberService.selectMemberInfo(request);
        } catch (Exception e) {
            e.printStackTrace();
            return failure();
        }
        return success(memberDto);
    }

}
