package com.morevorg.crm.service.mapper;

import com.morevorg.crm.domain.Client;
import com.morevorg.crm.domain.Contact;
import com.morevorg.crm.service.dto.ContactDto;
import org.springframework.stereotype.Component;

@Component
public class ContactMapper {

    public ContactDto toDto(Contact entity) {
        if (entity == null) {
            return null;
        }
        ContactDto dto = new ContactDto();
        dto.setId(entity.getId());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        Client client = entity.getClient();
        if (client != null) {
            dto.setClientId(client.getId());
            dto.setClientCompanyName(client.getCompanyName());
        }
        return dto;
    }

    public void updateEntityFromDto(ContactDto dto, Contact entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setEmail(dto.getEmail());
        entity.setPhone(dto.getPhone());
    }
}
