package com.morevorg.crm.events;

import com.morevorg.crm.service.TaskService;
import com.morevorg.crm.service.dto.TaskDto;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class TaskNotificationScheduler {

    private final TaskService taskService;
    private final SimpMessagingTemplate messagingTemplate;

    public TaskNotificationScheduler(TaskService taskService,
                                     SimpMessagingTemplate messagingTemplate) {
        this.taskService = taskService;
        this.messagingTemplate = messagingTemplate;
    }

    @Scheduled(fixedDelayString = "60000")
    public void notifyOverdueTasks() {
        LocalDateTime now = LocalDateTime.now();
        List<TaskDto> overdue = taskService.findOverdue(now);
        if (overdue.isEmpty()) {
            return;
        }
        NotificationMessage message = new NotificationMessage(
                "TASK_OVERDUE",
                "There are " + overdue.size() + " overdue tasks",
                null,
                null
        );
        messagingTemplate.convertAndSend("/topic/tasks-overdue", message);
    }
}
