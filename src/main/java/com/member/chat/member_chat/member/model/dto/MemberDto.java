package com.member.chat.member_chat.member.model.dto;

import com.member.chat.member_chat.member.model.entity.Member;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class MemberDto {

    private Long id;
    private String password;
    private String name;
    private String profile;
    public static MemberDto fromEntity(Member memberEntity) {
        return MemberDto.builder()
                .id(memberEntity.getId())
                .name(memberEntity.getName())
                .build();
    }

    // 채팅방 목록 조회시 참여자 정보 조회 생성자
    public MemberDto(Long id, String name, String profile) {
        this.id = id;
        this.name = name;
        this.profile = profile;
    }
    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public void setName(String name) {
        this.name = name;
    }
}
