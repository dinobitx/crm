package com.morevorg.crm.service.mapper;

import com.morevorg.crm.domain.Client;
import com.morevorg.crm.domain.Contact;
import com.morevorg.crm.domain.Task;
import com.morevorg.crm.service.dto.TaskDto;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskDto toDto(Task entity) {
        if (entity == null) {
            return null;
        }
        TaskDto dto = new TaskDto();
        dto.setId(entity.getId());
        dto.setDescription(entity.getDescription());
        dto.setStatus(entity.getStatus());
        dto.setDueDate(entity.getDueDate());
        Contact contact = entity.getContact();
        if (contact != null) {
            dto.setContactId(contact.getId());
            String fn = contact.getFirstName() != null ? contact.getFirstName() : "";
            String ln = contact.getLastName() != null ? contact.getLastName() : "";
            dto.setContactName((fn + " " + ln).trim());
            Client client = contact.getClient();
            if (client != null) {
                dto.setClientId(client.getId());
                dto.setClientName(client.getCompanyName());
            }
        }
        return dto;
    }

    public void updateEntityFromDto(TaskDto dto, Task entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setDescription(dto.getDescription());
        entity.setDueDate(dto.getDueDate());
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
    }
}
