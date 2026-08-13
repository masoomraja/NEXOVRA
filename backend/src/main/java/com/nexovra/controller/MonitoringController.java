package com.nexovra.controller;

import com.nexovra.dto.MonitoringEventRequest;
import com.nexovra.entity.AnomalyEvent;
import com.nexovra.entity.MonitoringEvent;
import com.nexovra.service.AnomalyDetectionService;
import com.nexovra.service.MonitoringService;
import com.nexovra.service.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
@CrossOrigin(origins = "*")
public class MonitoringController {
    
    @Autowired
    private MonitoringService monitoringService;
    
    @Autowired
    private ValidationService validationService;
    
    @Autowired
    private AnomalyDetectionService anomalyDetectionService;

    @Autowired
    private com.nexovra.repository.MonitoringEventRepository monitoringEventRepository;
    
    @PostMapping
    public ResponseEntity<?> createMonitoringEvent(@RequestBody MonitoringEventRequest request) {
        try {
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
                .body("Error processing monitoring event: " + e.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<List<MonitoringEvent>> getAllEvents() {
        return ResponseEntity.ok(monitoringEventRepository.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<MonitoringEvent> getEventById(@PathVariable Long id) {
        return monitoringEventRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}