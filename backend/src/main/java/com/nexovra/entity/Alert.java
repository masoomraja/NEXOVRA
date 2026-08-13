package com.nexovra.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "anomaly_event_id")
    private Long anomalyEventId;
    
    @Column(name = "channel")
    private String channel;
    
    @Column(name = "status")
    private String status;
    
    @Column(name = "sent_at")
    private LocalDateTime sentAt;
    
    @Column(name = "message", columnDefinition = "TEXT")
    private String message;
    
    // Constructors
    public Alert() {}
    
    public Alert(Long anomalyEventId, String channel, String status, LocalDateTime sentAt, String message) {
        this.anomalyEventId = anomalyEventId;
        this.channel = channel;
        this.status = status;
        this.sentAt = sentAt;
        this.message = message;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getAnomalyEventId() { return anomalyEventId; }
    public void setAnomalyEventId(Long anomalyEventId) { this.anomalyEventId = anomalyEventId; }
    
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}