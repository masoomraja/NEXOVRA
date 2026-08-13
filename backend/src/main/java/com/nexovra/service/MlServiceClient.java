package com.nexovra.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexovra.dto.AnomalyPredictionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class MlServiceClient {
    
    @Value("${ml-service.url}")
    private String mlServiceUrl;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public MlServiceClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }
    
    public AnomalyPredictionResponse predictAnomaly(Map<String, Double> features) {
        try {
            // Prepare the request payload
            String url = mlServiceUrl + "/predict";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // Create JSON payload for ML service
            Map<String, Object> payload = Map.of("features", features);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            
            // Call the ML service
            String response = restTemplate.postForObject(url, entity, String.class);
            
            // Parse the response
            return objectMapper.readValue(response, AnomalyPredictionResponse.class);
            
        } catch (RestClientException e) {
            throw new RuntimeException("Error calling ML service: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error processing ML prediction response: " + e.getMessage(), e);
        }
    }
    
    public boolean isModelHealthy() {
        try {
            String url = mlServiceUrl + "/health";
            String response = restTemplate.getForObject(url, String.class);
            return "healthy".equalsIgnoreCase(response);
        } catch (Exception e) {
            return false;
        }
    }
}