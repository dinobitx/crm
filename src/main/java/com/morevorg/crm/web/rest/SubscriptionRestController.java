package com.morevorg.crm.web.rest;

import com.morevorg.crm.service.SubscriptionService;
import com.morevorg.crm.service.dto.SubscriptionDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionRestController {

    private final SubscriptionService subscriptionService;

    public SubscriptionRestController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    public List<SubscriptionDto> getForCurrentUser() {
        return subscriptionService.findForCurrentUser();
    }

    @PostMapping("/clients/{clientId}")
    public ResponseEntity<SubscriptionDto> subscribeClient(@PathVariable Long clientId) {
        SubscriptionDto subscription = subscriptionService.subscribeToClient(clientId);
        return ResponseEntity.ok(subscription);
    }

    @PostMapping("/tasks/{taskId}")
    public ResponseEntity<SubscriptionDto> subscribeTask(@PathVariable Long taskId) {
        SubscriptionDto subscription = subscriptionService.subscribeToTask(taskId);
        return ResponseEntity.ok(subscription);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> unsubscribe(@PathVariable Long id) {
        subscriptionService.unsubscribe(id);
        return ResponseEntity.noContent().build();
    }
}
