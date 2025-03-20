package com.member.chat.member_chat.chat.model.dto;

import com.member.chat.member_chat.chat.model.entity.ChatLog;
import com.member.chat.member_chat.common.util.date.DateFormatUtil;
import com.member.chat.member_chat.member.model.dto.MemberDto;
import lombok.*;

import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@ToString
public class ChatLogDto {

    private Long id;
    private MemberDto sender;
    private String createDate;
    private String message;
    private int readCnt;
    private boolean isMyMessage;

    public static ChatLogDto buildDto(Map<String, Object> map , MemberDto memberDto) {

        return ChatLogDto.builder()
                .id((Long) map.get("id"))
                .sender(memberDto)
                .createDate((String) map.get("createTime"))
                .message((String) map.get("message"))
                .readCnt((Integer) map.get("readCnt"))
                .isMyMessage((Boolean) map.get("isMyMessage"))
                .build();
    }
}
