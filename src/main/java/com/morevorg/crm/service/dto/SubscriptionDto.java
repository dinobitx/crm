package com.morevorg.crm.service.dto;

import com.morevorg.crm.domain.SubscriptionType;
import lombok.Data;

@Data
public class SubscriptionDto {
    private Long id;
    private SubscriptionType type;
    private Long targetId;
    private Long userId;
    private String username;
}
