package com.member.chat.member_chat.member.repository.jpa;

import com.member.chat.member_chat.member.model.entity.Member;
import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberJpaRepository extends JpaRepository<Member,Long> {
    // Spring Data JPA 쿼리 메서드 정의
    Optional<Member> findByName(String name);

    // Default 메서드에서 Optional 처리
    default Member findByNameOrThrow(String name) {
        return findByName(name)
                .orElseThrow(() -> new RuntimeException("User not found with name: " + name));
    }


    default Member findByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }
}
