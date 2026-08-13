package com.nexovra.service;

import com.nexovra.entity.AnomalyEvent;
import com.nexovra.entity.Incident;
import com.nexovra.repository.IncidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class IncidentService {

    @Autowired
    private IncidentRepository incidentRepository;

    public Incident createIncidentForAnomaly(AnomalyEvent anomalyEvent) {
        // Prevent duplicate incidents for the same anomaly event
        Optional<Incident> existing = incidentRepository.findAll().stream()
                .filter(i -> anomalyEvent.getId().equals(i.getAnomalyEventId()))
                .findFirst();
        
        if (existing.isPresent()) {
            return existing.get();
        }

        String title = "Anomaly Detected - Severity: " + anomalyEvent.getSeverity();
        String description = "Automated incident generated. " + anomalyEvent.getDescription();

        Incident incident = new Incident(
                anomalyEvent.getId(),
                title,
                description,
                anomalyEvent.getSeverity(),
                "OPEN"
        );
        incident.setCreatedAt(LocalDateTime.now());

        return incidentRepository.save(incident);
    }

    public List<Incident> getAllIncidents() {
        return incidentRepository.findAll();
    }

    public Optional<Incident> getIncidentById(Long id) {
        return incidentRepository.findById(id);
    }

    public Incident acknowledgeIncident(Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found with ID: " + id));
        
        if ("OPEN".equals(incident.getStatus())) {
            incident.setStatus("ACKNOWLEDGED");
            incident.setAcknowledgedAt(LocalDateTime.now());
            return incidentRepository.save(incident);
        }
        return incident;
    }

    public Incident resolveIncident(Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found with ID: " + id));
        
        if (!"RESOLVED".equals(incident.getStatus())) {
            if (incident.getAcknowledgedAt() == null) {
                incident.setAcknowledgedAt(LocalDateTime.now());
            }
            incident.setStatus("RESOLVED");
            incident.setResolvedAt(LocalDateTime.now());
            return incidentRepository.save(incident);
        }
        return incident;
    }
}
