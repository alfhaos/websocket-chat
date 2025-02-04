package com.member.chat.member_chat.common.util;

import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public class CommonCreateEntity {

    @CreatedDate
    @Comment("생성일")
    protected LocalDateTime createdTime;

    @Comment("생성자")
    protected String createUser;

    @PrePersist
    public void prePersist() {
        this.createdTime = LocalDateTime.now();
    }


    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }
}
