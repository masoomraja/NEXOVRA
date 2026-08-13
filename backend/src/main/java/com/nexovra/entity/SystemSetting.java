package com.nexovra.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_settings")
public class SystemSetting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "email_alerts_enabled")
    private Boolean emailAlertsEnabled;
    
    @Column(name = "slack_alerts_enabled")
    private Boolean slackAlertsEnabled;
    
    @Column(name = "anomaly_threshold")
    private Double anomalyThreshold;
    
    @Column(name = "critical_threshold")
    private Double criticalThreshold;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public SystemSetting() {}
    
    public SystemSetting(Boolean emailAlertsEnabled, Boolean slackAlertsEnabled, 
                        Double anomalyThreshold, Double criticalThreshold) {
        this.emailAlertsEnabled = emailAlertsEnabled;
        this.slackAlertsEnabled = slackAlertsEnabled;
        this.anomalyThreshold = anomalyThreshold;
        this.criticalThreshold = criticalThreshold;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Boolean getEmailAlertsEnabled() { return emailAlertsEnabled; }
    public void setEmailAlertsEnabled(Boolean emailAlertsEnabled) { this.emailAlertsEnabled = emailAlertsEnabled; }
    
    public Boolean getSlackAlertsEnabled() { return slackAlertsEnabled; }
    public void setSlackAlertsEnabled(Boolean slackAlertsEnabled) { this.slackAlertsEnabled = slackAlertsEnabled; }
    
    public Double getAnomalyThreshold() { return anomalyThreshold; }
    public void setAnomalyThreshold(Double anomalyThreshold) { this.anomalyThreshold = anomalyThreshold; }
    
    public Double getCriticalThreshold() { return criticalThreshold; }
    public void setCriticalThreshold(Double criticalThreshold) { this.criticalThreshold = criticalThreshold; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}