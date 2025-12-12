package com.morevorg.crm.repository;

import com.morevorg.crm.domain.Task;
import com.morevorg.crm.domain.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatus(TaskStatus status);

    List<Task> findByContactId(Long contactId);

    List<Task> findByContactClientId(Long clientId);

    List<Task> findByDueDateBefore(LocalDateTime before);
}
