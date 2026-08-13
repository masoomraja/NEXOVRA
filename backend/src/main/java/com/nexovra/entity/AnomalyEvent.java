package com.nexovra.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "anomaly_events")
public class AnomalyEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "monitoring_event_id")
    private Long monitoringEventId;
    
    @Column(name = "anomaly_score")
    private Double anomalyScore;
    
    @Column(name = "is_anomaly")
    private Boolean isAnomaly;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "severity")
    private Severity severity;
    
    @Column(name = "detected_at")
    private LocalDateTime detectedAt;
    
    @Column(name = "status")
    private String status;
    
    @Column(name = "description")
    private String description;
    
    // Constructors
    public AnomalyEvent() {}
    
    public AnomalyEvent(Long monitoringEventId, Double anomalyScore, Boolean isAnomaly, 
                       Severity severity, LocalDateTime detectedAt, String status, String description) {
        this.monitoringEventId = monitoringEventId;
        this.anomalyScore = anomalyScore;
        this.isAnomaly = isAnomaly;
        this.severity = severity;
        this.detectedAt = detectedAt;
        this.status = status;
        this.description = description;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getMonitoringEventId() { return monitoringEventId; }
    public void setMonitoringEventId(Long monitoringEventId) { this.monitoringEventId = monitoringEventId; }
    
    public Double getAnomalyScore() { return anomalyScore; }
    public void setAnomalyScore(Double anomalyScore) { this.anomalyScore = anomalyScore; }
    
    public Boolean isAnomaly() { return isAnomaly; }
    public void setAnomaly(Boolean anomaly) { isAnomaly = anomaly; }
    
    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }
    
    public LocalDateTime getDetectedAt() { return detectedAt; }
    public void setDetectedAt(LocalDateTime detectedAt) { this.detectedAt = detectedAt; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public enum Severity {
        LOW, MEDIUM, HIGH, CRITICAL
    }
}