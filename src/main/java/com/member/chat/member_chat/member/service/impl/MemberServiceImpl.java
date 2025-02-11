package com.member.chat.member_chat.member.service.impl;

import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.dto.MemberRequestDto;
import com.member.chat.member_chat.member.model.request.MemberSigninRecord;
import com.member.chat.member_chat.member.repository.MemberRepository;
import com.member.chat.member_chat.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {
    private final MemberRepository memberRepository;

    @Override
    public MemberDto selectMemberInfo(MemberSigninRecord request) {
        return memberRepository.selectMemberInfo(request);
    }

    @Override
    public MemberDto selectMemberByName(String name) {
        return memberRepository.selectMemberByName(name);
    }
}
