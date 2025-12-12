package com.morevorg.crm.web.rest;

import com.morevorg.crm.service.ClientService;
import com.morevorg.crm.service.dto.ClientDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientRestController {

    private final ClientService clientService;

    public ClientRestController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/search")
    public List<ClientDto> search(@RequestParam String query) {
        return clientService.search(query);
    }

    @GetMapping
    public List<ClientDto> getAll() {
        return clientService.findAll();
    }

    @GetMapping("/{id}")
    public ClientDto getOne(@PathVariable Long id) {
        return clientService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ClientDto> create(@RequestBody ClientDto client) {
        ClientDto created = clientService.create(client);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientDto> update(@PathVariable Long id,
                                            @RequestBody ClientDto client) {
        ClientDto updated = clientService.update(id, client);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
