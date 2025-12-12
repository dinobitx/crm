package com.morevorg.crm.service.mapper;

import com.morevorg.crm.domain.ChatRoom;
import com.morevorg.crm.domain.Task;
import com.morevorg.crm.service.dto.ChatRoomDto;
import org.springframework.stereotype.Component;

@Component
public class ChatRoomMapper {

    public ChatRoomDto toDto(ChatRoom entity) {
        if (entity == null) {
            return null;
        }
        ChatRoomDto dto = new ChatRoomDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        Task task = entity.getTask();
        if (task != null) {
            dto.setTaskId(task.getId());
        }
        return dto;
    }
}
