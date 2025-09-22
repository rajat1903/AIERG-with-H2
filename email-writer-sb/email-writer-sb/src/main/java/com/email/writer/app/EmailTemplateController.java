package com.email.writer.app;

import com.email.writer.model.EmailTemplate;
import com.email.writer.template.EmailTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/templates")
@CrossOrigin(origins = "*")
public class EmailTemplateController {
    
    private final EmailTemplateService emailTemplateService;
    
    @Autowired
    public EmailTemplateController(EmailTemplateService emailTemplateService) {
        this.emailTemplateService = emailTemplateService;
    }
    
    // Create a new template
    @PostMapping
    public ResponseEntity<EmailTemplate> createTemplate(@RequestBody EmailTemplate template) {
        try {
            EmailTemplate createdTemplate = emailTemplateService.createTemplate(template);
            return new ResponseEntity<>(createdTemplate, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
    
    // Get all templates
    @GetMapping
    public ResponseEntity<List<EmailTemplate>> getAllTemplates() {
        List<EmailTemplate> templates = emailTemplateService.getAllTemplates();
        return new ResponseEntity<>(templates, HttpStatus.OK);
    }
    
    // Get template by ID
    @GetMapping("/{id}")
    public ResponseEntity<EmailTemplate> getTemplateById(@PathVariable("id") Long id) {
        return emailTemplateService.getTemplateById(id)
                .map(template -> new ResponseEntity<>(template, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    // Get template by name
    @GetMapping("/name/{name}")
    public ResponseEntity<EmailTemplate> getTemplateByName(@PathVariable("name") String name) {
        return emailTemplateService.getTemplateByName(name)
                .map(template -> new ResponseEntity<>(template, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    // Get templates by tone
    @GetMapping("/tone/{tone}")
    public ResponseEntity<List<EmailTemplate>> getTemplatesByTone(@PathVariable("tone") String tone) {
        List<EmailTemplate> templates = emailTemplateService.getTemplatesByTone(tone);
        return new ResponseEntity<>(templates, HttpStatus.OK);
    }
    
    // Update a template
    @PutMapping("/{id}")
    public ResponseEntity<EmailTemplate> updateTemplate(@PathVariable("id") Long id, @RequestBody EmailTemplate template) {
        try {
            EmailTemplate updatedTemplate = emailTemplateService.updateTemplate(id, template);
            return new ResponseEntity<>(updatedTemplate, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }
    
    // Delete a template
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteTemplate(@PathVariable("id") Long id) {
        try {
            emailTemplateService.deleteTemplate(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}