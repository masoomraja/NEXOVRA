package com.nexovra.service;

import com.nexovra.dto.MonitoringEventRequest;
import com.nexovra.entity.MonitoringEvent;
import com.nexovra.repository.MonitoringEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MonitoringService {
    
    @Autowired
    private MonitoringEventRepository monitoringEventRepository;
    
    public MonitoringEvent createMonitoringEvent(MonitoringEventRequest request) {
        MonitoringEvent event = new MonitoringEvent(
            request.getTimestamp(),
            request.getCpuUsage(),
            request.getMemoryUsage(),
            request.getDiskUsage(),
            request.getRequestCount(),
            request.getResponseTime(),
            request.getErrorRate(),
            request.getActiveUsers()
        );
        
        return monitoringEventRepository.save(event);
    }
}