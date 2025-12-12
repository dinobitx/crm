package com.morevorg.crm.service.dto;

import com.morevorg.crm.domain.TaskStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TaskDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String description;
    private TaskStatus status;
    private LocalDateTime dueDate;
    private Long contactId;
    private Long clientId;
    private String contactName;
    private String clientName;
}
