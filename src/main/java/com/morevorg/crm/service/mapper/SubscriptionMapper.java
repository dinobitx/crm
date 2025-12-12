package com.morevorg.crm.service.mapper;

import com.morevorg.crm.domain.Subscription;
import com.morevorg.crm.domain.User;
import com.morevorg.crm.service.dto.SubscriptionDto;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionMapper {

    public SubscriptionDto toDto(Subscription entity) {
        if (entity == null) {
            return null;
        }
        SubscriptionDto dto = new SubscriptionDto();
        dto.setId(entity.getId());
        dto.setType(entity.getType());
        dto.setTargetId(entity.getTargetId());
        User user = entity.getUser();
        if (user != null) {
            dto.setUserId(user.getId());
            dto.setUsername(user.getUsername());
        }
        return dto;
    }
}
