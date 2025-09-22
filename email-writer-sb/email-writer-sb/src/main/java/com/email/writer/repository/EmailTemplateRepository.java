package com.email.writer.repository;

import com.email.writer.model.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailTemplateRepository extends JpaRepository<EmailTemplate, Long> {
    
    // Find template by name
    Optional<EmailTemplate> findByTemplateName(String templateName);
    
    // Find templates by tone
    List<EmailTemplate> findByTone(String tone);
    
    // Check if template with name exists
    boolean existsByTemplateName(String templateName);
}