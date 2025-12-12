package com.morevorg.crm.service.dto;

import com.morevorg.crm.domain.SubscriptionType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationDto {
    private Long id;
    private SubscriptionType type;
    private Long targetId;
    private String event;
    private String message;
    private LocalDateTime createdAt;
    private boolean read;
}
