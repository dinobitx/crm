package com.morevorg.crm.service;

import com.morevorg.crm.domain.Client;
import com.morevorg.crm.domain.Contact;
import com.morevorg.crm.repository.ClientRepository;
import com.morevorg.crm.repository.ContactRepository;
import com.morevorg.crm.service.dto.ContactDto;
import com.morevorg.crm.service.mapper.ContactMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ContactService {

    private final ContactRepository contactRepository;
    private final ClientRepository clientRepository;
    private final SubscriptionService subscriptionService;
    private final AuditService auditService;
    private final ContactMapper contactMapper;

    public ContactService(ContactRepository contactRepository,
                          ClientRepository clientRepository,
                          SubscriptionService subscriptionService,
                          AuditService auditService,
                          ContactMapper contactMapper) {
        this.contactRepository = contactRepository;
        this.clientRepository = clientRepository;
        this.subscriptionService = subscriptionService;
        this.auditService = auditService;
        this.contactMapper = contactMapper;
    }

    @Transactional(readOnly = true)
    public List<ContactDto> search(String query) {
        if (query == null || query.isBlank()) {
            return contactRepository.findAll().stream()
                    .map(contactMapper::toDto)
                    .toList();
        }
        String term = query.trim();
        return contactRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(term, term, term)
                .stream()
                .map(contactMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ContactDto> findAll() {
        return contactRepository.findAll().stream()
                .map(contactMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContactDto findById(Long id) {
        Contact contact = contactRepository.findById(id).orElseThrow();
        return contactMapper.toDto(contact);
    }

    @Transactional(readOnly = true)
    public List<ContactDto> findByClient(Long clientId) {
        return contactRepository.findByClientId(clientId).stream()
                .map(contactMapper::toDto)
                .toList();
    }

    public ContactDto createForClient(Long clientId, ContactDto dto) {
        Client client = clientRepository.findById(clientId).orElseThrow();
        Contact contact = new Contact();
        contactMapper.updateEntityFromDto(dto, contact);
        contact.setClient(client);
        Contact saved = contactRepository.save(contact);
        auditService.audit("CONTACT_CREATE", "Contact id=" + saved.getId() + " clientId=" + clientId);
        return contactMapper.toDto(saved);
    }

    public ContactDto update(Long id, ContactDto dto) {
        Contact existing = contactRepository.findById(id).orElseThrow();
        contactMapper.updateEntityFromDto(dto, existing);
        Contact saved = contactRepository.save(existing);
        auditService.audit("CONTACT_UPDATE", "Contact id=" + saved.getId());
        return contactMapper.toDto(saved);
    }

    @Transactional
    @CacheEvict(cacheNames = { "tasksByClient", "tasksByStatus" }, allEntries = true)
    public void delete(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact not found"));

        contactRepository.deleteById(id);
        contact.getTasks().forEach(t ->
                subscriptionService.deleteAllForTask(t.getId())
        );
        auditService.audit("CONTACT_DELETE", "Contact id=" + id);
    }
}

