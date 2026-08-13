package com.nexovra.controller;

import com.nexovra.dto.MonitoringEventRequest;
import com.nexovra.entity.AnomalyEvent;
import com.nexovra.entity.MonitoringEvent;
import com.nexovra.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/anomalies")
@CrossOrigin(origins = "*")
public class AnomalyController {
    
    @Autowired
    private MonitoringService monitoringService;
    
    @Autowired
    private ValidationService validationService;
    
    @Autowired
    private DataPreprocessingService preprocessingService;
    
    @Autowired
    private MlServiceClient mlServiceClient;
    
    @Autowired
    private AnomalyDetectionService anomalyDetectionService;
    
    @Autowired
    private AlertService alertService;
    
    @Autowired
    private DataGeneratorService dataGeneratorService;
    
    @Autowired
    private com.nexovra.repository.AnomalyEventRepository anomalyEventRepository;

    @PostMapping("/demo")
    public ResponseEntity<?> generateDemoData() {
        try {
            MonitoringEventRequest request = dataGeneratorService.isAnomalyDetected() ? 
                dataGeneratorService.generateAnomalyData() : 
                dataGeneratorService.generateNormalData();
            
            // Validate the incoming data
            if (!validationService.validateMonitoringData(request)) {
                return ResponseEntity.badRequest()
                    .body("Invalid monitoring data: " + validationService.getValidationErrorMessage(request));
            }
            
            // Create monitoring event in database
            MonitoringEvent event = monitoringService.createMonitoringEvent(request);
            
            // Run real anomaly detection using ML service
            AnomalyEvent anomalyEvent = anomalyDetectionService.detectAnomaly(event);
            
            return ResponseEntity.ok(anomalyEvent);
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body("Error generating demo data: " + e.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<List<AnomalyEvent>> getAllAnomalies() {
        return ResponseEntity.ok(anomalyEventRepository.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<AnomalyEvent> getAnomalyById(@PathVariable Long id) {
        return anomalyEventRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}