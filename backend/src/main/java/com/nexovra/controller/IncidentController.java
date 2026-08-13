package com.nexovra.controller;

import com.nexovra.entity.Incident;
import com.nexovra.service.IncidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@CrossOrigin(origins = "*")
public class IncidentController {

    @Autowired
    private IncidentService incidentService;

    @GetMapping
    public ResponseEntity<List<Incident>> getAllIncidents() {
        return ResponseEntity.ok(incidentService.getAllIncidents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getIncidentById(@PathVariable Long id) {
        return incidentService.getIncidentById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/acknowledge")
    public ResponseEntity<?> acknowledgeIncident(@PathVariable Long id) {
        try {
            Incident acknowledged = incidentService.acknowledgeIncident(id);
            return ResponseEntity.ok(acknowledged);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error acknowledging incident: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<?> resolveIncident(@PathVariable Long id) {
        try {
            Incident resolved = incidentService.resolveIncident(id);
            return ResponseEntity.ok(resolved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error resolving incident: " + e.getMessage());
        }
    }
}
