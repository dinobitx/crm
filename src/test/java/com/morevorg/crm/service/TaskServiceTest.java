package com.morevorg.crm.service;

import com.morevorg.crm.domain.Contact;
import com.morevorg.crm.domain.SubscriptionType;
import com.morevorg.crm.domain.Task;
import com.morevorg.crm.domain.TaskStatus;
import com.morevorg.crm.repository.ContactRepository;
import com.morevorg.crm.repository.TaskRepository;
import com.morevorg.crm.service.dto.TaskDto;
import com.morevorg.crm.service.mapper.TaskMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private ContactRepository contactRepository;
    @Mock
    private AuditService auditService;
    @Mock
    private TaskMapper taskMapper;
    @Mock
    private SubscriptionService subscriptionService;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(
                taskRepository,
                contactRepository,
                auditService,
                taskMapper,
                subscriptionService
        );
    }

    @Test
    void createForContactShouldSetDefaultsAndNotify() {
        Long contactId = 10L;

        Contact contact = new Contact();
        contact.setId(contactId);

        when(contactRepository.findById(contactId)).thenReturn(Optional.of(contact));

        TaskDto toSaveDto = new TaskDto();
        toSaveDto.setDescription("Test");

        Task savedEntity = new Task();
        savedEntity.setId(1L);
        savedEntity.setStatus(TaskStatus.OPEN);
        savedEntity.setContact(contact);

        TaskDto savedDto = new TaskDto();
        savedDto.setId(1L);
        savedDto.setStatus(TaskStatus.OPEN);
        savedDto.setContactId(contactId);

        when(taskRepository.save(any(Task.class))).thenReturn(savedEntity);
        when(taskMapper.toDto(savedEntity)).thenReturn(savedDto);

        TaskDto result = taskService.createForContact(contactId, toSaveDto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo(TaskStatus.OPEN);
        assertThat(result.getContactId()).isEqualTo(contactId);

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(taskCaptor.capture());
        Task captured = taskCaptor.getValue();
        assertThat(captured.getContact()).isEqualTo(contact);
        assertThat(captured.getStatus()).isEqualTo(TaskStatus.OPEN);

        verify(auditService).audit(eq("TASK_CREATE"), contains("Task id="));
        verify(subscriptionService).notifySubscribers(
                eq(SubscriptionType.TASK),
                eq(1L),
                eq("TASK_CREATED"),
                eq("Task created")
        );
    }

    @Test
    void updateStatusShouldChangeStatusAndNotify() {
        Long contactId = 10L;

        Contact contact = new Contact();
        contact.setId(contactId);

        Task existing = new Task();
        existing.setId(2L);
        existing.setStatus(TaskStatus.OPEN);
        existing.setContact(contact);

        Task saved = new Task();
        saved.setId(2L);
        saved.setStatus(TaskStatus.DONE);
        saved.setContact(contact);

        TaskDto savedDto = new TaskDto();
        savedDto.setId(2L);
        savedDto.setStatus(TaskStatus.DONE);
        savedDto.setContactId(contactId);

        when(taskRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(existing)).thenReturn(saved);
        when(taskMapper.toDto(saved)).thenReturn(savedDto);

        TaskDto result = taskService.updateStatus(2L, TaskStatus.DONE);

        assertThat(result.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(result.getId()).isEqualTo(2L);

        verify(taskRepository).save(existing);
        verify(auditService).audit(eq("TASK_STATUS_CHANGE"), contains("Task id=2"));
        verify(subscriptionService).notifySubscribers(
                eq(SubscriptionType.TASK),
                eq(2L),
                eq("TASK_STATUS_CHANGE"),
                eq("Task status changed to DONE")
        );
    }
}
