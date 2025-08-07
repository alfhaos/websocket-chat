package com.member.chat.member_chat.chat.model.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NotificationDto {
    private String id;
    private String target;
    private String description;
    private String date;
    private String image;
    private int type;
    private String location;
    private String locationLabel;
    private String status;
    private boolean readed;
}
