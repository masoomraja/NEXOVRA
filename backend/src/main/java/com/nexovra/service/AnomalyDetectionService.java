package com.nexovra.service;

import com.nexovra.dto.AnomalyPredictionResponse;
import com.nexovra.entity.AnomalyEvent;
import com.nexovra.entity.MonitoringEvent;
import com.nexovra.repository.AnomalyEventRepository;
import com.nexovra.repository.SystemSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class AnomalyDetectionService {
    
    @Autowired
    private MlServiceClient mlServiceClient;
    
    @Autowired
    private DataPreprocessingService preprocessingService;
    
    @Autowired
    private SystemSettingRepository systemSettingRepository;
    
    @Autowired
    private AnomalyEventRepository anomalyEventRepository;

    @Autowired
    private IncidentService incidentService;

    @Autowired
    private AlertService alertService;
    
    public AnomalyEvent detectAnomaly(MonitoringEvent monitoringEvent) {
        try {
            // Convert MonitoringEvent to DTO for processing
            var request = new com.nexovra.dto.MonitoringEventRequest(
                monitoringEvent.getTimestamp(),
                monitoringEvent.getCpuUsage(),
                monitoringEvent.getMemoryUsage(),
                monitoringEvent.getDiskUsage(),
                monitoringEvent.getRequestCount(),
                monitoringEvent.getResponseTime(),
                monitoringEvent.getErrorRate(),
                monitoringEvent.getActiveUsers()
            );
            
            // Preprocess features
            Map<String, Double> features = preprocessingService.preprocessFeatures(request);
            Map<String, Double> normalizedFeatures = preprocessingService.normalizeFeatures(features);
            
            // Call ML service for prediction
            AnomalyPredictionResponse prediction = mlServiceClient.predictAnomaly(normalizedFeatures);
            
            // Determine severity based on anomaly score and system thresholds
            AnomalyEvent.Severity severity = classifySeverity(prediction.getAnomalyScore());
            
            // Create and save anomaly event
            AnomalyEvent anomalyEvent = new AnomalyEvent(
                monitoringEvent.getId(),
                prediction.getAnomalyScore(),
                prediction.getIsAnomaly(),
                severity,
                LocalDateTime.now(),
                "DETECTED",
                generateDescription(monitoringEvent, prediction)
            );
            
            AnomalyEvent savedEvent = anomalyEventRepository.save(anomalyEvent);

            // If it is an anomaly, route alerts and create incidents automatically
            if (Boolean.TRUE.equals(savedEvent.isAnomaly())) {
                if (savedEvent.getSeverity() == AnomalyEvent.Severity.HIGH || 
                    savedEvent.getSeverity() == AnomalyEvent.Severity.CRITICAL) {
                    try {
                        incidentService.createIncidentForAnomaly(savedEvent);
                    } catch (Exception ex) {
                        System.err.println("Failed to auto-create incident: " + ex.getMessage());
                    }
                }
                try {
                    alertService.sendAlertsIfNeeded(savedEvent);
                } catch (Exception ex) {
                    System.err.println("Failed to send alerts: " + ex.getMessage());
                }
            }
            
            return savedEvent;
            
        } catch (Exception e) {
            throw new RuntimeException("Error during anomaly detection: " + e.getMessage(), e);
        }
    }
    
    private AnomalyEvent.Severity classifySeverity(Double score) {
        // Get thresholds from system settings
        var systemSettings = systemSettingRepository.findAll();
        Double anomalyThreshold = -0.5;  // default value
        Double criticalThreshold = -0.8; // default value
        
        if (!systemSettings.isEmpty()) {
            var setting = systemSettings.get(0);
            if (setting.getAnomalyThreshold() != null) {
                anomalyThreshold = setting.getAnomalyThreshold();
            }
            if (setting.getCriticalThreshold() != null) {
                criticalThreshold = setting.getCriticalThreshold();
            }
        }
        
        // Classify severity based on score
        if (score != null && score <= criticalThreshold) {
            return AnomalyEvent.Severity.CRITICAL;
        } else if (score != null && score <= anomalyThreshold) {
            return AnomalyEvent.Severity.HIGH;
        } else if (score != null && score <= 0.0) {
            return AnomalyEvent.Severity.MEDIUM;
        } else {
            return AnomalyEvent.Severity.LOW;
        }
    }
    
    private String generateDescription(MonitoringEvent event, AnomalyPredictionResponse prediction) {
        StringBuilder description = new StringBuilder();
        
        if (event.getCpuUsage() != null) {
            description.append("CPU: ").append(String.format("%.1f", event.getCpuUsage())).append("%\n");
        }
        if (event.getMemoryUsage() != null) {
            description.append("Memory: ").append(String.format("%.1f", event.getMemoryUsage())).append("%\n");
        }
        if (event.getResponseTime() != null) {
            description.append("Response Time: ").append(String.format("%.0f", event.getResponseTime())).append("ms\n");
        }
        if (event.getErrorRate() != null) {
            description.append("Error Rate: ").append(String.format("%.1f", event.getErrorRate())).append("%\n");
        }
        
        if (prediction.getAnomalyScore() != null) {
            description.append("Anomaly Score: ").append(String.format("%.2f", prediction.getAnomalyScore()));
        }
        
        return description.toString();
    }
}