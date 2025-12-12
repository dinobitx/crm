package com.morevorg.crm.service;

import com.morevorg.crm.domain.Subscription;
import com.morevorg.crm.domain.SubscriptionType;
import com.morevorg.crm.domain.User;
import com.morevorg.crm.service.dto.SubscriptionDto;
import com.morevorg.crm.repository.SubscriptionRepository;
import com.morevorg.crm.repository.UserRepository;
import com.morevorg.crm.service.mapper.SubscriptionMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final SubscriptionMapper subscriptionMapper;
    private final NotificationService notificationService;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               UserRepository userRepository,
                               AuditService auditService,
                               SubscriptionMapper subscriptionMapper,
                               NotificationService notificationService) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.subscriptionMapper = subscriptionMapper;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionDto> findForCurrentUser() {
        User user = getCurrentUser();
        return subscriptionRepository.findByUserUsername(user.getUsername()).stream()
                .map(subscriptionMapper::toDto)
                .toList();
    }

    public SubscriptionDto subscribeToClient(Long clientId) {
        User user = getCurrentUser();

        Optional<Subscription> existing = subscriptionRepository
                .findByUserUsernameAndTypeAndTargetId(
                        user.getUsername(),
                        SubscriptionType.CLIENT,
                        clientId
                );
        if (existing.isPresent()) {
            return subscriptionMapper.toDto(existing.get());
        }

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setType(SubscriptionType.CLIENT);
        subscription.setTargetId(clientId);
        Subscription saved = subscriptionRepository.save(subscription);
        auditService.audit("SUBSCRIBE_CLIENT", "user=" + user.getUsername() + " clientId=" + clientId);
        return subscriptionMapper.toDto(saved);
    }

    public SubscriptionDto subscribeToTask(Long taskId) {
        User user = getCurrentUser();

        Optional<Subscription> existing = subscriptionRepository
                .findByUserUsernameAndTypeAndTargetId(
                        user.getUsername(),
                        SubscriptionType.TASK,
                        taskId
                );
        if (existing.isPresent()) {
            return subscriptionMapper.toDto(existing.get());
        }

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setType(SubscriptionType.TASK);
        subscription.setTargetId(taskId);
        Subscription saved = subscriptionRepository.save(subscription);
        auditService.audit("SUBSCRIBE_TASK", "user=" + user.getUsername() + " taskId=" + taskId);
        return subscriptionMapper.toDto(saved);
    }

    public void unsubscribe(Long subscriptionId) {
        User user = getCurrentUser();
        Subscription subscription = subscriptionRepository.findById(subscriptionId).orElseThrow();
        if (subscription.getUser().getId().equals(user.getId())) {
            subscriptionRepository.delete(subscription);
            auditService.audit("UNSUBSCRIBE", "user=" + user.getUsername() + " subId=" + subscriptionId);
        }
    }

    public void notifySubscribers(SubscriptionType type, Long targetId, String event, String message) {
        List<Subscription> subs = subscriptionRepository.findByTypeAndTargetId(type, targetId);
        if (subs.isEmpty()) {
            return;
        }
        notificationService.sendToSubscribers(subs, type, targetId, event, message);
    }

    @Transactional
    public void deleteAllForClient(Long clientId) {
        if (clientId != null) {
            subscriptionRepository.deleteByTypeAndTargetId(SubscriptionType.CLIENT, clientId);
        }
    }

    @Transactional
    public void deleteAllForTask(Long taskId) {
        if (taskId != null) {
            subscriptionRepository.deleteByTypeAndTargetId(SubscriptionType.TASK, taskId);
        }
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : null;
        if (username == null) {
            throw new IllegalStateException("No authenticated user");
        }
        return userRepository.findByUsername(username).orElseThrow();
    }
}
