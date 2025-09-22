package com.email.writer.config;

import com.email.writer.model.EmailTemplate;
import com.email.writer.template.EmailTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {
    
    private final EmailTemplateService emailTemplateService;
    
    @Autowired
    public DataLoader(EmailTemplateService emailTemplateService) {
        this.emailTemplateService = emailTemplateService;
    }
    
    @Override
    public void run(String... args) throws Exception {
        // Check if templates already exist
        if (emailTemplateService.getAllTemplates().isEmpty()) {
            // Load default templates
            loadDefaultTemplates();
        }
    }
    
    private void loadDefaultTemplates() {
        // Professional template
        EmailTemplate professionalTemplate = new EmailTemplate();
        professionalTemplate.setTemplateName("professional");
        professionalTemplate.setTone("professional");
        professionalTemplate.setContent("Dear [Recipient Name],\n\nThank you for your email regarding [topic]. I appreciate you bringing this to my attention.\n\n[Provide detailed response or information here]\n\nPlease let me know if you need any further assistance.\n\nBest regards,\n[Your Name]");
        emailTemplateService.createTemplate(professionalTemplate);
        
        // Friendly template
        EmailTemplate friendlyTemplate = new EmailTemplate();
        friendlyTemplate.setTemplateName("friendly");
        friendlyTemplate.setTone("friendly");
        friendlyTemplate.setContent("Hi [Recipient Name],\n\nThanks so much for reaching out! I hope this message finds you well.\n\n[Provide warm, conversational response here]\n\nLet me know if there's anything else I can help with.\n\nTake care,\n[Your Name]");
        emailTemplateService.createTemplate(friendlyTemplate);
        
        // Formal template
        EmailTemplate formalTemplate = new EmailTemplate();
        formalTemplate.setTemplateName("formal");
        formalTemplate.setTone("formal");
        formalTemplate.setContent("Dear Mr./Ms. [Last Name],\n\nI am writing in response to your email of [date].\n\n[Provide formal, structured response here]\n\nI trust this addresses your concerns. Please do not hesitate to contact me should you require additional information.\n\nYours sincerely,\n[Your Full Name]\n[Your Title]");
        emailTemplateService.createTemplate(formalTemplate);
        
        // Informal template
        EmailTemplate informalTemplate = new EmailTemplate();
        informalTemplate.setTemplateName("informal");
        informalTemplate.setTone("informal");
        informalTemplate.setContent("Hey [First Name],\n\nJust saw your email - thanks for the heads up!\n\n[Provide casual, direct response here]\n\nCatch you later,\n[Your Name]");
        emailTemplateService.createTemplate(informalTemplate);
        
        System.out.println("Default email templates loaded into the database.");
    }
}