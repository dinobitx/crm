package com.morevorg.crm.service;

import com.morevorg.crm.domain.Contact;
import com.morevorg.crm.domain.SubscriptionType;
import com.morevorg.crm.domain.Task;
import com.morevorg.crm.domain.TaskStatus;
import com.morevorg.crm.repository.ContactRepository;
import com.morevorg.crm.repository.TaskRepository;
import com.morevorg.crm.service.dto.TaskDto;
import com.morevorg.crm.service.mapper.TaskMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final ContactRepository contactRepository;
    private final AuditService auditService;
    private final TaskMapper taskMapper;
    private final SubscriptionService subscriptionService;

    public TaskService(TaskRepository taskRepository,
                       ContactRepository contactRepository,
                       AuditService auditService,
                       TaskMapper taskMapper,
                       SubscriptionService subscriptionService) {
        this.taskRepository = taskRepository;
        this.contactRepository = contactRepository;
        this.auditService = auditService;
        this.taskMapper = taskMapper;
        this.subscriptionService = subscriptionService;
    }

    @Transactional(readOnly = true)
    public List<TaskDto> findAll() {
        return taskRepository.findAll().stream()
                .map(taskMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskDto findById(Long id) {
        Task task = taskRepository.findById(id).orElseThrow();
        return taskMapper.toDto(task);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "tasksByStatus")
    public List<TaskDto> findByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status).stream()
                .map(taskMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskDto> findByContact(Long contactId) {
        return taskRepository.findByContactId(contactId).stream()
                .map(taskMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "tasksByClient")
    public List<TaskDto> findByClient(Long clientId) {
        return taskRepository.findByContactClientId(clientId).stream()
                .map(taskMapper::toDto)
                .toList();
    }

    @CacheEvict(cacheNames = {"tasksByClient", "tasksByStatus"}, allEntries = true)
    public TaskDto createForContact(Long contactId, TaskDto dto) {
        Contact contact = contactRepository.findById(contactId).orElseThrow();
        Task task = new Task();
        taskMapper.updateEntityFromDto(dto, task);
        task.setId(null);
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.OPEN);
        }
        task.setContact(contact);
        Task saved = taskRepository.save(task);

        auditService.audit("TASK_CREATE", "Task id=" + saved.getId() + " contactId=" + contactId);

        notifySubscribers(saved, "TASK_CREATED", "Task created");
        return taskMapper.toDto(saved);
    }

    @CacheEvict(cacheNames = {"tasksByClient", "tasksByStatus"}, allEntries = true)
    public TaskDto update(Long id, TaskDto dto) {
        Task existing = taskRepository.findById(id).orElseThrow();
        taskMapper.updateEntityFromDto(dto, existing);
        Task saved = taskRepository.save(existing);

        auditService.audit("TASK_UPDATE", "Task id=" + saved.getId());

        notifySubscribers(saved, "TASK_UPDATED", "Task updated");
        return taskMapper.toDto(saved);
    }

    @CacheEvict(cacheNames = {"tasksByClient", "tasksByStatus"}, allEntries = true)
    public TaskDto updateStatus(Long id, TaskStatus status) {
        Task existing = taskRepository.findById(id).orElseThrow();
        existing.setStatus(status);
        Task saved = taskRepository.save(existing);

        auditService.audit("TASK_STATUS_CHANGE",
                "Task id=" + saved.getId() + " status=" + status);

        notifySubscribers(saved, "TASK_STATUS_CHANGE", "Task status changed to " + status);
        return taskMapper.toDto(saved);
    }

    @CacheEvict(cacheNames = {"tasksByClient", "tasksByStatus"}, allEntries = true)
    @Transactional
    public void delete(Long id) {
        Task existing = taskRepository.findById(id).orElseThrow();
        Long clientId = existing.getContact() != null && existing.getContact().getClient() != null
                ? existing.getContact().getClient().getId()
                : null;

        taskRepository.deleteById(id);
        auditService.audit("TASK_DELETE", "Task id=" + id);

        subscriptionService.notifySubscribers(
                SubscriptionType.TASK,
                id,
                "TASK_DELETED",
                "Task deleted"
        );
        if (clientId != null) {
            subscriptionService.notifySubscribers(
                    SubscriptionType.CLIENT,
                    clientId,
                    "TASK_DELETED",
                    "Task deleted for client " + clientId
            );
        }
        subscriptionService.deleteAllForTask(id);
    }

    @Transactional(readOnly = true)
    public List<TaskDto> findOverdue(LocalDateTime before) {
        return taskRepository.findByDueDateBefore(before).stream()
                .map(taskMapper::toDto)
                .toList();
    }

    private void notifySubscribers(Task task, String event, String message) {
        Long taskId = task.getId();
        Long clientId = task.getContact() != null && task.getContact().getClient() != null
                ? task.getContact().getClient().getId()
                : null;

        subscriptionService.notifySubscribers(
                SubscriptionType.TASK,
                taskId,
                event,
                message
        );
        if (clientId != null) {
            subscriptionService.notifySubscribers(
                    SubscriptionType.CLIENT,
                    clientId,
                    event,
                    message + " (client " + clientId + ")");
        }
    }
}


