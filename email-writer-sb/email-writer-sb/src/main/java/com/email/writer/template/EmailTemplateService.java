package com.email.writer.template;

import com.email.writer.model.EmailTemplate;
import com.email.writer.repository.EmailTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmailTemplateService {
    
    private final EmailTemplateRepository emailTemplateRepository;
    
    @Autowired
    public EmailTemplateService(EmailTemplateRepository emailTemplateRepository) {
        this.emailTemplateRepository = emailTemplateRepository;
    }
    
    // Create a new template
    public EmailTemplate createTemplate(EmailTemplate template) {
        if (emailTemplateRepository.existsByTemplateName(template.getTemplateName())) {
            throw new IllegalArgumentException("Template with name '" + template.getTemplateName() + "' already exists");
        }
        return emailTemplateRepository.save(template);
    }
    
    // Get all templates
    public List<EmailTemplate> getAllTemplates() {
        return emailTemplateRepository.findAll();
    }
    
    // Get template by ID
    public Optional<EmailTemplate> getTemplateById(Long id) {
        return emailTemplateRepository.findById(id);
    }
    
    // Get template by name
    public Optional<EmailTemplate> getTemplateByName(String name) {
        return emailTemplateRepository.findByTemplateName(name);
    }
    
    // Get templates by tone
    public List<EmailTemplate> getTemplatesByTone(String tone) {
        return emailTemplateRepository.findByTone(tone);
    }
    
    // Update a template
    public EmailTemplate updateTemplate(Long id, EmailTemplate template) {
        return emailTemplateRepository.findById(id)
                .map(existingTemplate -> {
                    existingTemplate.setTemplateName(template.getTemplateName());
                    existingTemplate.setContent(template.getContent());
                    existingTemplate.setTone(template.getTone());
                    return emailTemplateRepository.save(existingTemplate);
                })
                .orElseThrow(() -> new RuntimeException("Template not found with id: " + id));
    }
    
    // Delete a template
    public void deleteTemplate(Long id) {
        if (!emailTemplateRepository.existsById(id)) {
            throw new RuntimeException("Template not found with id: " + id);
        }
        emailTemplateRepository.deleteById(id);
    }
}