package com.nexovra.scheduler;

import com.nexovra.dto.MonitoringEventRequest;
import com.nexovra.entity.MonitoringEvent;
import com.nexovra.service.AnomalyDetectionService;
import com.nexovra.service.DataGeneratorService;
import com.nexovra.service.MonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MonitoringScheduler {

    @Autowired
    private DataGeneratorService dataGeneratorService;

    @Autowired
    private MonitoringService monitoringService;

    @Autowired
    private AnomalyDetectionService anomalyDetectionService;

    // Execute background metrics generation and anomaly analysis every 10 seconds
    @Scheduled(fixedRate = 10000)
    public void generateAndAnalyzeMetrics() {
        try {
            // Generate simulated metrics (5% chance of being an anomaly)
            MonitoringEventRequest request = dataGeneratorService.isAnomalyDetected() ? 
                dataGeneratorService.generateAnomalyData() : 
                dataGeneratorService.generateNormalData();
            
            // Save metrics to the database
            MonitoringEvent event = monitoringService.createMonitoringEvent(request);
            
            // Analyze the metrics using the Isolation Forest model
            anomalyDetectionService.detectAnomaly(event);
            
        } catch (Exception e) {
            System.err.println("Error in background monitoring scheduler: " + e.getMessage());
        }
    }
}
