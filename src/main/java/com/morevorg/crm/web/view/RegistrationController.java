package com.morevorg.crm.web.view;

import com.morevorg.crm.service.UserService;
import com.morevorg.crm.web.dto.RegistrationForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") @Valid RegistrationForm form,
                           BindingResult bindingResult,
                           Model model) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.reject("password_mismatch", "Passwords do not match");
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            userService.registerUser(form.getUsername(), form.getPassword());
        } catch (IllegalArgumentException e) {
            bindingResult.reject("username_taken", e.getMessage());
            return "register";
        }
        model.addAttribute("registered", true);
        return "login";
    }
}

