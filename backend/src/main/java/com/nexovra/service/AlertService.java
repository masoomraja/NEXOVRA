package com.nexovra.service;

import com.nexovra.entity.Alert;
import com.nexovra.entity.AnomalyEvent;
import com.nexovra.repository.AlertRepository;
import com.nexovra.repository.SystemSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AlertService {
    
    @Autowired
    private AlertRepository alertRepository;
    
    @Autowired
    private JavaMailSender emailSender;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private SystemSettingRepository systemSettingRepository;

    @Value("${alert.slack.webhook-url}")
    private String slackWebhookUrl;
    
    public void sendAlertsIfNeeded(AnomalyEvent anomalyEvent) {
        if (anomalyEvent == null || !Boolean.TRUE.equals(anomalyEvent.isAnomaly())) {
            return;
        }

        boolean emailEnabled = true;
        boolean slackEnabled = true;

        var settings = systemSettingRepository.findAll();
        if (!settings.isEmpty()) {
            var setting = settings.get(0);
            emailEnabled = Boolean.TRUE.equals(setting.getEmailAlertsEnabled());
            slackEnabled = Boolean.TRUE.equals(setting.getSlackAlertsEnabled());
        }

        if (emailEnabled) {
            try {
                sendAlert(anomalyEvent, "EMAIL");
            } catch (Exception e) {
                System.err.println("Failed to send Email alert: " + e.getMessage());
            }
        }

        if (slackEnabled) {
            try {
                sendAlert(anomalyEvent, "SLACK");
            } catch (Exception e) {
                System.err.println("Failed to send Slack alert: " + e.getMessage());
            }
        }
    }

    public void sendAlert(AnomalyEvent anomalyEvent, String channel) {
        try {
            // Create alert record in database
            Alert alert = new Alert();
            alert.setAnomalyEventId(anomalyEvent.getId());
            alert.setChannel(channel);
            alert.setStatus("SENT");
            alert.setSentAt(LocalDateTime.now());
            
            if ("EMAIL".equalsIgnoreCase(channel)) {
                sendEmailAlert(anomalyEvent);
                alert.setMessage("Email alert sent successfully");
            } else if ("SLACK".equalsIgnoreCase(channel)) {
                if (slackWebhookUrl != null && !slackWebhookUrl.isEmpty() && !slackWebhookUrl.contains("your/slack/webhook")) {
                    sendSlackWebhookAlert(anomalyEvent);
                    alert.setMessage("Slack alert sent successfully via Webhook");
                } else {
                    alert.setMessage("Slack alert sent successfully (simulated: webhook not configured)");
                }
            }
            
            alertRepository.save(alert);
        } catch (Exception e) {
            throw new RuntimeException("Error sending alert: " + e.getMessage(), e);
        }
    }
    
    private void sendEmailAlert(AnomalyEvent anomalyEvent) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("admin@nexovra.com"); // In production, this would come from settings
            message.setSubject("🚨 NEXOVRA — Critical Anomaly Detected");
            
            StringBuilder body = new StringBuilder();
            body.append("NEXOVRA AI MONITORING SYSTEM\n\n");
            body.append("Critical anomaly detected.\n\n");
            body.append("Severity: ").append(anomalyEvent.getSeverity()).append("\n");
            body.append("Anomaly Score: ").append(String.format("%.2f", anomalyEvent.getAnomalyScore())).append("\n\n");
            body.append("Details:\n").append(anomalyEvent.getDescription()).append("\n\n");
            body.append("Timestamp: ").append(anomalyEvent.getDetectedAt().toString()).append("\n");
            body.append("Open NEXOVRA Dashboard at http://localhost:3000\n");
            
            message.setText(body.toString());
            emailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Error sending email alert: " + e.getMessage(), e);
        }
    }

    private void sendSlackWebhookAlert(AnomalyEvent anomalyEvent) {
        try {
            Map<String, Object> payload = Map.of(
                "text", "🚨 *NEXOVRA — Anomaly Detected*\n" +
                        "*Severity:* `" + anomalyEvent.getSeverity() + "`\n" +
                        "*Anomaly Score:* `" + String.format("%.2f", anomalyEvent.getAnomalyScore()) + "`\n" +
                        "*Timestamp:* " + anomalyEvent.getDetectedAt().toString() + "\n" +
                        "*Details:*\n" + anomalyEvent.getDescription()
            );
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            restTemplate.postForLocation(slackWebhookUrl, entity);
        } catch (Exception e) {
            throw new RuntimeException("Failed to post to Slack webhook: " + e.getMessage(), e);
        }
    }
    
    public List<Alert> getRecentAlerts() {
        return alertRepository.findAll();
    }
}