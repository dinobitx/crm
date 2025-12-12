package com.morevorg.crm.web.rest;

import com.morevorg.crm.domain.TaskStatus;
import com.morevorg.crm.service.TaskService;
import com.morevorg.crm.service.dto.TaskDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskRestController {

    private final TaskService taskService;

    public TaskRestController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskDto> getAll(@RequestParam(required = false) String status,
                                @RequestParam(required = false) String dueBefore,
                                @RequestParam(required = false) Long contactId,
                                @RequestParam(required = false) Long clientId) {
        if (dueBefore != null) {
            LocalDateTime before = LocalDateTime.parse(dueBefore);
            return taskService.findOverdue(before);
        }
        if (contactId != null) {
            return taskService.findByContact(contactId);
        }
        if (clientId != null) {
            return taskService.findByClient(clientId);
        }
        if (status != null) {
            TaskStatus taskStatus = TaskStatus.valueOf(status);
            return taskService.findByStatus(taskStatus);
        }
        return taskService.findAll();
    }

    @GetMapping("/{id}")
    public TaskDto getOne(@PathVariable Long id) {
        return taskService.findById(id);
    }

    @PostMapping("/contact/{contactId}")
    public ResponseEntity<TaskDto> createForContact(@PathVariable Long contactId,
                                                    @RequestBody TaskDto task) {
        TaskDto created = taskService.createForContact(contactId, task);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> update(@PathVariable Long id,
                                          @RequestBody TaskDto task) {
        TaskDto updated = taskService.update(id, task);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskDto> updateStatus(@PathVariable Long id,
                                                @RequestParam String status) {
        TaskStatus taskStatus = TaskStatus.valueOf(status);
        TaskDto updated = taskService.updateStatus(id, taskStatus);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
