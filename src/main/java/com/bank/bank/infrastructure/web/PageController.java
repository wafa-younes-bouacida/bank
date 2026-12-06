package com.bank.bank.infrastructure.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PageController {

    @GetMapping("/accounts")
    public String accountsPage() {
        return "accounts";
    }

    @GetMapping("/index")
    public String homePage() {
        return "index";
    }

    @GetMapping("/clients")
    public String clientsPage() {
        return "clients";
    }

    @GetMapping("/actions")
    public String actionsPage() {
        return "actions";
    }

    @GetMapping("/creation-compte/{id}")
    public String creationComptePage(@PathVariable String id, Model model) {
        model.addAttribute("clientId", id);
        return "FormCreationCompte";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }
}
