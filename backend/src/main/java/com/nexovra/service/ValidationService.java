package com.nexovra.service;

import com.nexovra.dto.MonitoringEventRequest;
import org.springframework.stereotype.Service;

@Service
public class ValidationService {
    
    public boolean validateMonitoringData(MonitoringEventRequest request) {
        // Validate all fields are present and within acceptable ranges
        
        if (request.getTimestamp() == null) {
            return false;
        }
        
        // Validate CPU usage (0-100)
        if (request.getCpuUsage() != null && (request.getCpuUsage() < 0 || request.getCpuUsage() > 100)) {
            return false;
        }
        
        // Validate Memory usage (0-100)
        if (request.getMemoryUsage() != null && (request.getMemoryUsage() < 0 || request.getMemoryUsage() > 100)) {
            return false;
        }
        
        // Validate Disk usage (0-100)
        if (request.getDiskUsage() != null && (request.getDiskUsage() < 0 || request.getDiskUsage() > 100)) {
            return false;
        }
        
        // Validate Error rate (0-100)
        if (request.getErrorRate() != null && (request.getErrorRate() < 0 || request.getErrorRate() > 100)) {
            return false;
        }
        
        // Validate Request count (>= 0)
        if (request.getRequestCount() != null && request.getRequestCount() < 0) {
            return false;
        }
        
        // Validate Response time (>= 0)
        if (request.getResponseTime() != null && request.getResponseTime() < 0) {
            return false;
        }
        
        // Validate Active users (>= 0)
        if (request.getActiveUsers() != null && request.getActiveUsers() < 0) {
            return false;
        }
        
        return true;
    }
    
    public String getValidationErrorMessage(MonitoringEventRequest request) {
        StringBuilder errorMessage = new StringBuilder();
        
        if (request.getTimestamp() == null) {
            errorMessage.append("Timestamp is required. ");
        }
        
        if (request.getCpuUsage() != null && (request.getCpuUsage() < 0 || request.getCpuUsage() > 100)) {
            errorMessage.append("CPU usage must be between 0 and 100. ");
        }
        
        if (request.getMemoryUsage() != null && (request.getMemoryUsage() < 0 || request.getMemoryUsage() > 100)) {
            errorMessage.append("Memory usage must be between 0 and 100. ");
        }
        
        if (request.getDiskUsage() != null && (request.getDiskUsage() < 0 || request.getDiskUsage() > 100)) {
            errorMessage.append("Disk usage must be between 0 and 100. ");
        }
        
        if (request.getErrorRate() != null && (request.getErrorRate() < 0 || request.getErrorRate() > 100)) {
            errorMessage.append("Error rate must be between 0 and 100. ");
        }
        
        if (request.getRequestCount() != null && request.getRequestCount() < 0) {
            errorMessage.append("Request count cannot be negative. ");
        }
        
        if (request.getResponseTime() != null && request.getResponseTime() < 0) {
            errorMessage.append("Response time cannot be negative. ");
        }
        
        if (request.getActiveUsers() != null && request.getActiveUsers() < 0) {
            errorMessage.append("Active users cannot be negative. ");
        }
        
        return errorMessage.toString().trim();
    }
}