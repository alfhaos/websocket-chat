package com.member.chat.member_chat.chat.repository.jpa;

import com.member.chat.member_chat.chat.model.entity.ChatLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatLogJpaRepository extends JpaRepository<ChatLog, Long> {
}
