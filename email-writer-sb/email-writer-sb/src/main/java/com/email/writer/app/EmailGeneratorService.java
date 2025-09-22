package com.email.writer.app;

import com.email.writer.model.EmailTemplate;
import com.email.writer.template.EmailTemplateService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;
import java.util.Optional;

@Service
public class EmailGeneratorService {

    private final WebClient webClient;
    private final EmailTemplateService emailTemplateService;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @Autowired
    public EmailGeneratorService(WebClient.Builder webClientBuilder, 
                                EmailTemplateService emailTemplateService) {
        this.webClient = webClientBuilder.build();
        this.emailTemplateService = emailTemplateService;
    }

    public String generateEmailReply(EmailRequest emailRequest) {
        // Build the prompt
        String prompt = buildPrompt(emailRequest);

        // Check if prompt is null
        if (prompt == null || prompt.isEmpty()) {
            throw new IllegalArgumentException("Prompt cannot be null or empty");
        }

        // Craft a request
        Map<String, Object> requestBody = Map.of(
                "contents", new Object[] {
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt)
                        })
                }
        );

        // Log the request body
        System.out.println("Request Body: " + requestBody);

        // Do request and get response
        String response = webClient.post()
                .uri(geminiApiUrl + geminiApiKey)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // Extract response content
        return extractResponseContent(response);
    }

    private String extractResponseContent(String response) {
        try{
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response);
            return rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
        }
        catch (Exception e){
            return "Error processing request: " + e.getMessage();
        }
    }

    private String buildPrompt(EmailRequest emailRequest) {
        StringBuilder prompt = new StringBuilder();
        
        // Check if we have a template for the requested tone
        if (emailRequest.getTone() != null && !emailRequest.getTone().isEmpty()) {
            Optional<EmailTemplate> templateOpt = emailTemplateService.getTemplateByName(emailRequest.getTone());
            
            if (templateOpt.isPresent()) {
                // Use template content if available
                EmailTemplate template = templateOpt.get();
                prompt.append("Generate a professional email reply using this template as a guide: \n")
                      .append(template.getContent())
                      .append("\n\nOriginal email: \n")
                      .append(emailRequest.getEmailContent());
                
                // Add tone instruction if specified in template
                if (template.getTone() != null && !template.getTone().isEmpty()) {
                    prompt.append("\n\nUse a ").append(template.getTone()).append(" tone.");
                }
            } else {
                // Default prompt when no template is found
                prompt.append("Generate a professional email reply for the following email content. The reply should be in a standard email format. Do not include a subject line. ");
                prompt.append("Use a ").append(emailRequest.getTone()).append(" tone.");
                prompt.append("\nOriginal email: \n").append(emailRequest.getEmailContent());
            }
        } else {
            // Basic prompt without tone
            prompt.append("Generate a professional email reply for the following email content. The reply should be in a standard email format. Do not include a subject line. ");
            prompt.append("\nOriginal email: \n").append(emailRequest.getEmailContent());
        }
        
        return prompt.toString();
    }
}
