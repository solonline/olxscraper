package com.olxscraper;

import com.olxscraper.model.Email;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class EmailController {
    @GetMapping("/emails")
    public String getEmails(Model model) {
        try {
            // chama o serviço para recuperar emails
            List<Email> emailList = GmailService.getEmails();
            model.addAttribute("emails", emailList);  // adiciona a lista de emails ao modelo
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "emails";
    }
}
