package com.member.chat.member_chat.chat.service;

import com.member.chat.member_chat.chat.model.dto.ChatMessageDto;
import com.member.chat.member_chat.chat.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService{

    private final ChatRepository chatRepository;
    @Override
    public List<Long> checkPrivateChatRoom(String sender, String target) {
        return chatRepository.checkPrivateChatRoom(sender, target);
    }

    @Override
    public Long createChatRoom(ChatMessageDto chatMessage) {
        return chatRepository.createChatRoom(chatMessage);
    }

    @Override
    public List<Long> selectMemberChatRoomsId(Long id) {
        return chatRepository.selectMemberChatRoomsId(id);
    }

    @Override
    public void insertChatLog(ChatMessageDto messageDto) {
        chatRepository.insertChatLog(messageDto);
    }
}
