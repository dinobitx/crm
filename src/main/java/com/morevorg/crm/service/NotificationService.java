package com.morevorg.crm.service;

import com.morevorg.crm.domain.Notification;
import com.morevorg.crm.domain.Subscription;
import com.morevorg.crm.domain.SubscriptionType;
import com.morevorg.crm.domain.User;
import com.morevorg.crm.service.dto.NotificationDto;
import com.morevorg.crm.repository.NotificationRepository;
import com.morevorg.crm.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository,
                               SimpMessagingTemplate messagingTemplate) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public void sendToSubscribers(List<Subscription> subscriptions,
                                  SubscriptionType type,
                                  Long targetId,
                                  String event,
                                  String message) {

        LocalDateTime now = LocalDateTime.now();

        for (Subscription sub : subscriptions) {
            User user = sub.getUser();

            Notification notification = new Notification();
            notification.setUser(user);
            notification.setType(type);
            notification.setTargetId(targetId);
            notification.setEvent(event);
            notification.setMessage(message);
            notification.setCreatedAt(now);
            notification.setRead(false);

            Notification saved = notificationRepository.save(notification);

            NotificationDto payload = toDto(saved);

            String destination = "/topic/notifications/" + user.getUsername();
            messagingTemplate.convertAndSend(destination, payload);
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> findForCurrentUser() {
        String username = getCurrentUsername();
        return notificationRepository
                .findTop50ByUserUsernameOrderByCreatedAtDesc(username)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countUnreadForCurrentUser() {
        String username = getCurrentUsername();
        return notificationRepository.countByUserUsernameAndReadIsFalse(username);
    }

    public void markAllReadForCurrentUser() {
        String username = getCurrentUsername();
        List<Notification> list =
                notificationRepository.findTop50ByUserUsernameOrderByCreatedAtDesc(username);
        for (Notification n : list) {
            n.setRead(true);
        }
        notificationRepository.saveAll(list);
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new IllegalStateException("No authenticated user");
        }
        return auth.getName();
    }

    private NotificationDto toDto(Notification n) {
        NotificationDto dto = new NotificationDto();
        dto.setId(n.getId());
        dto.setType(n.getType());
        dto.setTargetId(n.getTargetId());
        dto.setEvent(n.getEvent());
        dto.setMessage(n.getMessage());
        dto.setCreatedAt(n.getCreatedAt());
        dto.setRead(n.isRead());
        return dto;
    }
}
