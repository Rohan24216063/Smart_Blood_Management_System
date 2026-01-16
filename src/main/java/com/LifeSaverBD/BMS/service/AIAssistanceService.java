package com.LifeSaverBD.BMS.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AIAssistanceService {
    
    // OpenAI API Configuration
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    
    // API Key from Environment Variable (secure method)
    // Set in PowerShell: setx OPENAI_API_KEY "sk-your-key-here"
    // Or in .env file: OPENAI_API_KEY=sk-your-key-here
    private static final String OPENAI_API_KEY = getApiKey();
    
    /**
     * Retrieves OpenAI API Key from environment variable
     * Falls back to hardcoded key if environment variable not set (for backward compatibility)
     * @return API Key
     */
    private static String getApiKey() {
        // Try to get from environment variable first (RECOMMENDED)
        String envKey = System.getenv("OPENAI_API_KEY");
        
        if (envKey != null && !envKey.isEmpty()) {
            System.out.println("✅ Using OpenAI API Key from environment variable");
            return envKey;
        }
        
        // Fallback to hardcoded key (NOT RECOMMENDED for production)
        System.out.println("⚠️ WARNING: No API Key found in environment variable OPENAI_API_KEY");
        return "";
    }
    
    /**
     * Calls OpenAI Chat Completion API
     * @param messages List of conversation messages in OpenAI format
     * @return API response containing AI reply
     */
    public Map<String, Object> getChatCompletion(List<Map<String, String>> messages) {
        try {
            System.out.println("=== AI Assistant: Calling OpenAI API ===");
            System.out.println("📨 Messages: " + messages);
            
            RestTemplate restTemplate = new RestTemplate();
            
            // Prepare request headers with API key
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + OPENAI_API_KEY);
            
            // Prepare request body in OpenAI format
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-3.5-turbo"); // Using GPT-3.5 Turbo model
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7); // Controls randomness (0-2)
            requestBody.put("max_tokens", 1000); // Maximum response length
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // Make API call
            ResponseEntity<Map> response = restTemplate.exchange(
                OPENAI_API_URL,
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            System.out.println("✅ Response status: " + response.getStatusCode());
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                System.out.println("🎉 Success! Returning response to client");
                return response.getBody();
            }
            
            // Handle non-OK responses
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "OpenAI API returned status: " + response.getStatusCode());
            System.err.println("⚠️ Error: " + errorResponse.get("error"));
            return errorResponse;
            
        } catch (Exception e) {
            System.err.println("=== ❌ AI Assistant ERROR ===");
            System.err.println("Error type: " + e.getClass().getName());
            System.err.println("Error message: " + e.getMessage());
            
            // Print stack trace for debugging
            e.printStackTrace();
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to call OpenAI API: " + e.getMessage());
            return errorResponse;
        }
    }
}
