package com.morevorg.crm.web.rest;

import com.morevorg.crm.domain.Client;
import com.morevorg.crm.domain.Contact;
import com.morevorg.crm.domain.Task;
import com.morevorg.crm.domain.TaskStatus;
import com.morevorg.crm.repository.ClientRepository;
import com.morevorg.crm.repository.ContactRepository;
import com.morevorg.crm.repository.TaskRepository;
import com.morevorg.crm.service.dto.TaskDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskRestControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Contact contact;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        contactRepository.deleteAll();
        clientRepository.deleteAll();

        Client client = new Client();
        client.setCompanyName("Acme");
        client.setIndustry("IT");
        client.setAddress("Kyiv");
        client.setContacts(new ArrayList<>());
        client = clientRepository.save(client);

        Contact c = new Contact();
        c.setFirstName("John");
        c.setLastName("Doe");
        c.setEmail("john@example.com");
        c.setPhone("+123");
        c.setClient(client);
        contact = contactRepository.save(c);
    }

    @Test
    @WithMockUser(username = "test", roles = {"USER"})
    void createTaskAndChangeStatus() throws Exception {
        TaskDto dto = new TaskDto();
        dto.setDescription("Initial task");
        dto.setStatus(TaskStatus.OPEN);
        dto.setDueDate(LocalDateTime.now().plusDays(1));
        dto.setContactId(contact.getId());

        String body = objectMapper.writeValueAsString(dto);

        String response = mockMvc.perform(post("/api/tasks/contact/" + contact.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        TaskDto createdDto = objectMapper.readValue(response, TaskDto.class);

        mockMvc.perform(patch("/api/tasks/" + createdDto.getId() + "/status")
                        .param("status", "DONE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        Task reloaded = taskRepository.findById(createdDto.getId()).orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(TaskStatus.DONE);
    }
}
