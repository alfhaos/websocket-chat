package com.member.chat.member_chat.member.model.dto;

import lombok.Data;

@Data
public class MemberRequestDto {
    private Long id;
    private String password;
    private String name;
}
