package com.member.chat.member_chat.member.service.impl;

import com.member.chat.member_chat.member.model.entity.Member;
import com.member.chat.member_chat.member.repository.MemberRepository;
import com.member.chat.member_chat.member.repository.jpa.MemberJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class MemberServiceImplTest {

    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private MemberJpaRepository memberJpaRepository;

    @Test
    @Rollback(value = false)
    @Transactional
    public void sampleMemberInsert() {
        Member sender = Member.builder()
                .name("sender")
                .password("test123$")
                .build();

        Member target = Member.builder()
                .name("target")
                .password("test123$")
                .build();

        memberRepository.insertMember(sender);
        memberRepository.insertMember(target);

        Optional<Member> foundSender = memberJpaRepository.findByName("sender");
        Optional<Member> foundTarget = memberJpaRepository.findByName("target");

        assertTrue(foundSender.isPresent(), "Sender가 DB에 저장되지 않았습니다.");
        assertTrue(foundTarget.isPresent(), "Target이 DB에 저장되지 않았습니다.");
    }

}