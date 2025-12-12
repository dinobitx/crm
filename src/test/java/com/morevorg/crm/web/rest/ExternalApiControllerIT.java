package com.morevorg.crm.web.rest;

import com.morevorg.crm.domain.Client;
import com.morevorg.crm.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ExternalApiControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Value("${crm.external-api-key}")
    private String apiKey;

    @BeforeEach
    void setUp() {
        clientRepository.deleteAll();
        Client client = new Client();
        client.setCompanyName("External");
        client.setIndustry("Finance");
        client.setAddress("Lviv");
        client.setContacts(Collections.emptyList());
        clientRepository.save(client);
    }

    @Test
    void shouldRejectWithoutApiKey() throws Exception {
        mockMvc.perform(get("/api/v1/external/clients")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectWithWrongApiKey() throws Exception {
        mockMvc.perform(get("/api/v1/external/clients")
                        .header("X-API-KEY", "wrong-key")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnDataWithValidApiKey() throws Exception {
        mockMvc.perform(get("/api/v1/external/clients")
                        .header("X-API-KEY", apiKey)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
