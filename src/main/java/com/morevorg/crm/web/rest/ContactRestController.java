package com.morevorg.crm.web.rest;

import com.morevorg.crm.service.ContactService;
import com.morevorg.crm.service.dto.ContactDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacts")
public class ContactRestController {

    private final ContactService contactService;

    public ContactRestController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/search")
    public List<ContactDto> search(@RequestParam String query) {
        return contactService.search(query);
    }

    @GetMapping
    public List<ContactDto> getAll(@RequestParam(required = false) Long clientId) {
        if (clientId != null) {
            return contactService.findByClient(clientId);
        }
        return contactService.findAll();
    }

    @GetMapping("/{id}")
    public ContactDto getOne(@PathVariable Long id) {
        return contactService.findById(id);
    }

    @PostMapping("/client/{clientId}")
    public ResponseEntity<ContactDto> createForClient(@PathVariable Long clientId,
                                                      @RequestBody ContactDto contact) {
        ContactDto created = contactService.createForClient(clientId, contact);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactDto> update(@PathVariable Long id,
                                             @RequestBody ContactDto contact) {
        ContactDto updated = contactService.update(id, contact);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        contactService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
