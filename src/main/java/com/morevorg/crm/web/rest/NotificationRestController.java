package com.morevorg.crm.web.rest;

import com.morevorg.crm.service.dto.NotificationDto;
import com.morevorg.crm.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationRestController {

    private final NotificationService notificationService;

    public NotificationRestController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationDto> getForCurrentUser() {
        return notificationService.findForCurrentUser();
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount() {
        long count = notificationService.countUnreadForCurrentUser();
        return ResponseEntity.ok(count);
    }

    @PostMapping("/mark-read")
    public ResponseEntity<Void> markAllRead() {
        notificationService.markAllReadForCurrentUser();
        return ResponseEntity.noContent().build();
    }
}
