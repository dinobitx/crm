package com.morevorg.crm.service.mapper;

import com.morevorg.crm.domain.ChatMessage;
import com.morevorg.crm.domain.ChatRoom;
import com.morevorg.crm.domain.User;
import com.morevorg.crm.service.dto.ChatMessageDto;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageMapper {

    public ChatMessageDto toDto(ChatMessage entity) {
        if (entity == null) {
            return null;
        }
        ChatMessageDto dto = new ChatMessageDto();
        dto.setId(entity.getId());
        dto.setContent(entity.getContent());
        dto.setCreatedAt(entity.getCreatedAt());
        ChatRoom room = entity.getRoom();
        if (room != null) {
            dto.setRoomId(room.getId());
        }
        User sender = entity.getSender();
        if (sender != null) {
            dto.setSenderId(sender.getId());
            dto.setSenderUsername(sender.getUsername());
        }
        return dto;
    }
}
