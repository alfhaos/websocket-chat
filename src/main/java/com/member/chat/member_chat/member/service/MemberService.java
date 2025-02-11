package com.member.chat.member_chat.member.service;

import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.request.MemberSigninRecord;

public interface MemberService {
    
    // 사용자 로그인
    MemberDto selectMemberInfo(MemberSigninRecord request);

    // 사용자 id를 통한 사용자 정보 조회
    MemberDto selectMemberByName(String userId);
}
