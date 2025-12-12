package com.morevorg.crm.service;

import com.morevorg.crm.domain.Client;
import com.morevorg.crm.domain.Contact;
import com.morevorg.crm.domain.SubscriptionType;
import com.morevorg.crm.domain.Task;
import com.morevorg.crm.repository.ClientRepository;
import com.morevorg.crm.service.dto.ClientDto;
import com.morevorg.crm.service.mapper.ClientMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final SubscriptionService subscriptionService;
    private final AuditService auditService;
    private final ClientMapper clientMapper;


    public ClientService(ClientRepository clientRepository,
                         SubscriptionService subscriptionService,
                         AuditService auditService,
                         ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.subscriptionService = subscriptionService;
        this.auditService = auditService;
        this.clientMapper = clientMapper;
    }

    @Transactional(readOnly = true)
    @Cacheable("clients")
    public List<ClientDto> findAll() {
        return clientRepository.findAll().stream()
                .map(clientMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientDto findById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Client not found: " + id));
        return clientMapper.toDto(client);
    }

    @CacheEvict(cacheNames = "clients", allEntries = true)
    public ClientDto create(ClientDto dto) {
        Client entity = clientMapper.toEntity(dto);
        entity.setId(null);
        Client saved = clientRepository.save(entity);
        auditService.audit("CLIENT_CREATE", "Client id=" + saved.getId());
        return clientMapper.toDto(saved);
    }

    @CacheEvict(cacheNames = "clients", allEntries = true)
    public ClientDto update(Long id, ClientDto dto) {
        Client existing = clientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Client not found: " + id));
        clientMapper.updateEntityFromDto(dto, existing);
        Client saved = clientRepository.save(existing);
        auditService.audit("CLIENT_UPDATE", "Client id=" + id);
        return clientMapper.toDto(saved);
    }

    @Transactional
    @CacheEvict(cacheNames = { "clients", "tasksByClient", "tasksByStatus" }, allEntries = true)
    public void delete(Long id) {
        clientRepository.deleteById(id);
        subscriptionService.deleteAllForClient(id);
        auditService.audit("CLIENT_DELETE", "Client id=" + id);
    }

    @Transactional(readOnly = true)
    public List<ClientDto> search(String query) {
        if (query == null || query.isBlank()) {
            return clientRepository.findAll().stream()
                    .map(clientMapper::toDto)
                    .toList();
        }
        String term = query.trim();
        return clientRepository
                .findByCompanyNameContainingIgnoreCaseOrIndustryContainingIgnoreCase(term, term)
                .stream()
                .map(clientMapper::toDto)
                .toList();
    }
}

