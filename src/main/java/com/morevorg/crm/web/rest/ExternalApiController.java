package com.morevorg.crm.web.rest;

import com.morevorg.crm.domain.TaskStatus;
import com.morevorg.crm.service.ClientService;
import com.morevorg.crm.service.TaskService;
import com.morevorg.crm.service.dto.ClientDto;
import com.morevorg.crm.service.dto.TaskDto;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/external")
public class ExternalApiController {

    private final ClientService clientService;
    private final TaskService taskService;

    public ExternalApiController(ClientService clientService,
                                 TaskService taskService) {
        this.clientService = clientService;
        this.taskService = taskService;
    }

    @GetMapping("/clients")
    public List<ClientDto> getClients() {
        return clientService.findAll();
    }

    @GetMapping("/clients/{id}")
    public ClientDto getClient(@PathVariable Long id) {
        return clientService.findById(id);
    }

    @GetMapping("/tasks")
    public List<TaskDto> getTasks(@RequestParam(required = false) String status) {
        if (status != null) {
            return taskService.findByStatus(TaskStatus.valueOf(status));
        }
        return taskService.findAll();
    }

    @GetMapping("/tasks/{id}")
    public TaskDto getTask(@PathVariable Long id) {
        return taskService.findById(id);
    }
}
