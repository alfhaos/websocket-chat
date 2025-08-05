package com.member.chat.member_chat.chat.model.dto;

import com.member.chat.member_chat.member.model.dto.MemberDto;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewChatListDto {
    private String id;
    private String name;
    private String email;
    private String img;
    private String role;
    private long lastOnline;
    private String status;
    private String title;
    private PersonalInfo personalInfo;
    private List<Member> members;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonalInfo {
        private String birthday;
        private String phoneNumber;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Member {
        private String id;
        private String name;
        private String img;
        private String email;
    }

    public static NewChatListDto fromMember(MemberDto memberDto){

        return NewChatListDto.builder()
                .id(String.valueOf(memberDto.getId()))
                .name(memberDto.getName())
                .email(null)
                .img(memberDto.getProfile())
                .role(null)
                .lastOnline(0L)
                .status(null)
                .title(null)
                .personalInfo(PersonalInfo.builder()
                        .birthday(null)
                        .phoneNumber(null)
                        .build())
                .build();
    }
}
