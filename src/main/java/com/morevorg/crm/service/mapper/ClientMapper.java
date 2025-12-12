package com.morevorg.crm.service.mapper;

import com.morevorg.crm.domain.Client;
import com.morevorg.crm.service.dto.ClientDto;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public ClientDto toDto(Client entity) {
        if (entity == null) {
            return null;
        }
        ClientDto dto = new ClientDto();
        dto.setId(entity.getId());
        dto.setCompanyName(entity.getCompanyName());
        dto.setIndustry(entity.getIndustry());
        dto.setAddress(entity.getAddress());
        return dto;
    }

    public Client toEntity(ClientDto dto) {
        if (dto == null) {
            return null;
        }
        Client entity = new Client();
        entity.setId(dto.getId());
        entity.setCompanyName(dto.getCompanyName());
        entity.setIndustry(dto.getIndustry());
        entity.setAddress(dto.getAddress());
        return entity;
    }

    public void updateEntityFromDto(ClientDto dto, Client entity) {
        if (dto == null || entity == null) {
            return;
        }
        entity.setCompanyName(dto.getCompanyName());
        entity.setIndustry(dto.getIndustry());
        entity.setAddress(dto.getAddress());
    }
}
