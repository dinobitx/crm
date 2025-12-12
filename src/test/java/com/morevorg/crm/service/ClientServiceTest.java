package com.morevorg.crm.service;

import com.morevorg.crm.domain.Client;
import com.morevorg.crm.repository.ClientRepository;
import com.morevorg.crm.service.dto.ClientDto;
import com.morevorg.crm.service.mapper.ClientMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.contains;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClientServiceTest {

    private ClientRepository clientRepository;
    private AuditService auditService;
    private ClientMapper clientMapper;
    private ClientService clientService;

    @BeforeEach
    void setUp() {
        clientRepository = mock(ClientRepository.class);
        auditService = mock(AuditService.class);
        clientMapper = mock(ClientMapper.class);
        SubscriptionService subscriptionService = mock(SubscriptionService.class);
        clientService = new ClientService(clientRepository, subscriptionService, auditService, clientMapper);
    }

    @Test
    void createShouldSaveClientAndAudit() {
            ClientDto dto = new ClientDto();
            dto.setCompanyName("Test");

            Client toSave = new Client();
            toSave.setCompanyName("Test");

            Client savedEntity = new Client();
            savedEntity.setId(1L);
            savedEntity.setCompanyName("Test");

            ClientDto savedDto = new ClientDto();
            savedDto.setId(1L);
            savedDto.setCompanyName("Test");

            when(clientMapper.toEntity(dto)).thenReturn(toSave);
            when(clientRepository.save(toSave)).thenReturn(savedEntity);
            when(clientMapper.toDto(savedEntity)).thenReturn(savedDto);

            ClientDto result = clientService.create(dto);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getCompanyName()).isEqualTo("Test");

            ArgumentCaptor<Client> captor = ArgumentCaptor.forClass(Client.class);
            verify(clientRepository).save(captor.capture());
            verify(auditService).audit(eq("CLIENT_CREATE"), contains("Client id="));
            assertThat(captor.getValue().getCompanyName()).isEqualTo("Test");
    }

    @Test
    void updateShouldModifyClientAndAudit() {
        Client existing = new Client();
        existing.setId(5L);
        existing.setCompanyName("Old");
        existing.setIndustry("OldInd");
        existing.setAddress("OldAddr");

        when(clientRepository.findById(5L)).thenReturn(Optional.of(existing));

        Client saved = new Client();
        saved.setId(5L);
        saved.setCompanyName("New");
        saved.setIndustry("IT");
        saved.setAddress("Address");

        ClientDto updatedDto = new ClientDto();
        updatedDto.setCompanyName("New");
        updatedDto.setIndustry("IT");
        updatedDto.setAddress("Address");

        ClientDto savedDto = new ClientDto();
        savedDto.setId(5L);
        savedDto.setCompanyName("New");
        savedDto.setIndustry("IT");
        savedDto.setAddress("Address");

        when(clientRepository.save(existing)).thenReturn(saved);
        when(clientMapper.toDto(saved)).thenReturn(savedDto);

        ClientDto result = clientService.update(5L, updatedDto);

        assertThat(result.getCompanyName()).isEqualTo("New");
        assertThat(result.getIndustry()).isEqualTo("IT");
        assertThat(result.getAddress()).isEqualTo("Address");

        verify(auditService).audit(eq("CLIENT_UPDATE"), contains("Client id=5"));
    }
}

