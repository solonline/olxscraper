package com.olxscraper;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    @GetMapping("/")
    public String dashboard(Model model) {
        // adicionando dados dinâmicos ao modelo
        model.addAttribute("status", "Online");
        try {
            // obtém o número de emails da conta Gmail
            int emailsReceived = GmailService.getNumberOfEmails();

            // passa os dados para a view
            model.addAttribute("emailsReceived", emailsReceived);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("emailsReceived", "erro ao acessar a API do Gmail");
        }
        model.addAttribute("emailsProcessed", 45);
        model.addAttribute("cvsExtracted", 40);
        return "dashboard";
    }
}
