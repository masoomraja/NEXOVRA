package com.nexovra.service;

import com.nexovra.dto.MonitoringEventRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class DataGeneratorService {
    
    private final Random random = new Random();
    
    public MonitoringEventRequest generateNormalData() {
        return new MonitoringEventRequest(
            LocalDateTime.now(),
            40.0 + random.nextDouble() * 20, // CPU: 40-60%
            50.0 + random.nextDouble() * 20, // Memory: 50-70%
            60.0 + random.nextDouble() * 10, // Disk: 60-70%
            1000L + random.nextLong() * 5000, // Requests: 1000-6000
            100.0 + random.nextDouble() * 200, // Response Time: 100-300ms
            1.0 + random.nextDouble() * 2, // Error Rate: 1-3%
            500 + random.nextInt(500) // Active Users: 500-1000
        );
    }
    
    public MonitoringEventRequest generateAnomalyData() {
        return new MonitoringEventRequest(
            LocalDateTime.now(),
            90.0 + random.nextDouble() * 8, // CPU: 90-98%
            90.0 + random.nextDouble() * 6, // Memory: 90-96%
            70.0 + random.nextDouble() * 15, // Disk: 70-85%
            2000L + random.nextLong() * 3000, // Requests: 2000-5000
            3000.0 + random.nextDouble() * 500, // Response Time: 3000-3500ms
            40.0 + random.nextDouble() * 10, // Error Rate: 40-50%
            800 + random.nextInt(200) // Active Users: 800-1000
        );
    }
    
    public boolean isAnomalyDetected() {
        return random.nextDouble() < 0.05; // 5% chance of anomaly in demo data
    }
}