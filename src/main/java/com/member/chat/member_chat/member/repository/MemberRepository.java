package com.member.chat.member_chat.member.repository;

import com.member.chat.member_chat.member.model.dto.MemberDto;
import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.model.request.MemberSigninRecord;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MemberRepository {

    private final MemberJpaRepository memberJpaRepository;

    public MemberDto selectMemberInfo(MemberSigninRecord request) {

        return MemberDto.fromEntity(memberJpaRepository.findByNameOrThrow(request.name()));
    }

    public void insertMember(Member sender) {
        memberJpaRepository.save(sender);
    }

    public MemberDto selectMemberByName(String name) {
        Member member = memberJpaRepository.findByNameOrThrow(name);

        return MemberDto.fromEntity(member);
    }
}
