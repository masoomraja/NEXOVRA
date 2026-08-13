package com.nexovra.dto;

import java.time.LocalDateTime;

public class MonitoringEventRequest {
    private LocalDateTime timestamp;
    private Double cpuUsage;
    private Double memoryUsage;
    private Double diskUsage;
    private Long requestCount;
    private Double responseTime;
    private Double errorRate;
    private Integer activeUsers;
    
    // Constructors
    public MonitoringEventRequest() {}
    
    public MonitoringEventRequest(LocalDateTime timestamp, Double cpuUsage, Double memoryUsage, 
                                 Double diskUsage, Long requestCount, Double responseTime, 
                                 Double errorRate, Integer activeUsers) {
        this.timestamp = timestamp;
        this.cpuUsage = cpuUsage;
        this.memoryUsage = memoryUsage;
        this.diskUsage = diskUsage;
        this.requestCount = requestCount;
        this.responseTime = responseTime;
        this.errorRate = errorRate;
        this.activeUsers = activeUsers;
    }
    
    // Getters and Setters
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public Double getCpuUsage() { return cpuUsage; }
    public void setCpuUsage(Double cpuUsage) { this.cpuUsage = cpuUsage; }
    
    public Double getMemoryUsage() { return memoryUsage; }
    public void setMemoryUsage(Double memoryUsage) { this.memoryUsage = memoryUsage; }
    
    public Double getDiskUsage() { return diskUsage; }
    public void setDiskUsage(Double diskUsage) { this.diskUsage = diskUsage; }
    
    public Long getRequestCount() { return requestCount; }
    public void setRequestCount(Long requestCount) { this.requestCount = requestCount; }
    
    public Double getResponseTime() { return responseTime; }
    public void setResponseTime(Double responseTime) { this.responseTime = responseTime; }
    
    public Double getErrorRate() { return errorRate; }
    public void setErrorRate(Double errorRate) { this.errorRate = errorRate; }
    
    public Integer getActiveUsers() { return activeUsers; }
    public void setActiveUsers(Integer activeUsers) { this.activeUsers = activeUsers; }
}