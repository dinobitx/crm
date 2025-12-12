package com.morevorg.crm.web.view;

import com.morevorg.crm.service.ClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class ClientViewController {

    private final ClientService clientService;

    public ClientViewController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/clients")
    public String clients(Principal principal, Model model) {
        String username = principal != null ? principal.getName() : "anonymous";
        model.addAttribute("username", username);
        model.addAttribute("clients", clientService.findAll());
        return "clients";
    }
}
