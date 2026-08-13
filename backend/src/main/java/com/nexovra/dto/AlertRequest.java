package com.nexovra.dto;

public class AlertRequest {
    private Long anomalyEventId;
    private String channel;
    
    // Constructors
    public AlertRequest() {}
    
    public AlertRequest(Long anomalyEventId, String channel) {
        this.anomalyEventId = anomalyEventId;
        this.channel = channel;
    }
    
    // Getters and Setters
    public Long getAnomalyEventId() { return anomalyEventId; }
    public void setAnomalyEventId(Long anomalyEventId) { this.anomalyEventId = anomalyEventId; }
    
    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }
}