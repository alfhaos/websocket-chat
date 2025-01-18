package com.member.chat.member_chat.member.model.dto;

import com.member.chat.member_chat.member.model.entity.Member;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MemberDto {

    private Long id;
    private String password;
    private String name;

    public static MemberDto fromEntity(Member memberEntity) {
        return MemberDto.builder()
                .id(memberEntity.getId())
                .name(memberEntity.getName())
                .build();
    }
}
