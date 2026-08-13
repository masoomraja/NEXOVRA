package com.nexovra.service;

import com.nexovra.dto.MonitoringEventRequest;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DataPreprocessingService {
    
    public Map<String, Double> preprocessFeatures(MonitoringEventRequest request) {
        Map<String, Double> features = new HashMap<>();
        
        // Add all available features to the feature vector
        if (request.getCpuUsage() != null) {
            features.put("cpu_usage", request.getCpuUsage());
        }
        
        if (request.getMemoryUsage() != null) {
            features.put("memory_usage", request.getMemoryUsage());
        }
        
        if (request.getDiskUsage() != null) {
            features.put("disk_usage", request.getDiskUsage());
        }
        
        if (request.getRequestCount() != null) {
            features.put("request_count", request.getRequestCount().doubleValue());
        }
        
        if (request.getResponseTime() != null) {
            features.put("response_time", request.getResponseTime());
        }
        
        if (request.getErrorRate() != null) {
            features.put("error_rate", request.getErrorRate());
        }
        
        if (request.getActiveUsers() != null) {
            features.put("active_users", request.getActiveUsers().doubleValue());
        }
        
        return features;
    }
    
    public Map<String, Double> normalizeFeatures(Map<String, Double> features) {
        // Simple normalization to 0-1 range for better ML performance
        Map<String, Double> normalized = new HashMap<>();
        
        // Define ranges for each feature (these would come from training data in production)
        Map<String, double[]> ranges = new HashMap<>();
        ranges.put("cpu_usage", new double[]{0.0, 100.0});
        ranges.put("memory_usage", new double[]{0.0, 100.0});
        ranges.put("disk_usage", new double[]{0.0, 100.0});
        ranges.put("request_count", new double[]{0.0, 10000.0}); // Assuming max of 10k requests
        ranges.put("response_time", new double[]{0.0, 5000.0}); // Assuming max of 5s response time
        ranges.put("error_rate", new double[]{0.0, 100.0});
        ranges.put("active_users", new double[]{0.0, 5000.0}); // Assuming max of 5k users
        
        for (Map.Entry<String, Double> entry : features.entrySet()) {
            String featureName = entry.getKey();
            Double value = entry.getValue();
            
            if (ranges.containsKey(featureName)) {
                double[] range = ranges.get(featureName);
                double min = range[0];
                double max = range[1];
                
                // Normalize to 0-1 range
                if (max > min) {
                    normalized.put(featureName, (value - min) / (max - min));
                } else {
                    normalized.put(featureName, 0.0);
                }
            } else {
                normalized.put(featureName, value); // Keep as is if no normalization defined
            }
        }
        
        return normalized;
    }
}