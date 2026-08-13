package com.nexovra.controller;

import com.nexovra.entity.SystemSetting;
import com.nexovra.repository.SystemSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin(origins = "*")
public class SystemSettingController {

    @Autowired
    private SystemSettingRepository systemSettingRepository;

    @GetMapping
    public ResponseEntity<SystemSetting> getSettings() {
        List<SystemSetting> settings = systemSettingRepository.findAll();
        if (settings.isEmpty()) {
            SystemSetting defaultSetting = new SystemSetting(true, true, -0.5, -0.8);
            defaultSetting.setCreatedAt(LocalDateTime.now());
            defaultSetting.setUpdatedAt(LocalDateTime.now());
            return ResponseEntity.ok(systemSettingRepository.save(defaultSetting));
        }
        return ResponseEntity.ok(settings.get(0));
    }

    @PutMapping
    public ResponseEntity<?> updateSettings(@RequestBody SystemSetting request) {
        try {
            List<SystemSetting> settingsList = systemSettingRepository.findAll();
            SystemSetting setting;
            if (settingsList.isEmpty()) {
                setting = new SystemSetting();
                setting.setCreatedAt(LocalDateTime.now());
            } else {
                setting = settingsList.get(0);
            }
            
            if (request.getEmailAlertsEnabled() != null) {
                setting.setEmailAlertsEnabled(request.getEmailAlertsEnabled());
            }
            if (request.getSlackAlertsEnabled() != null) {
                setting.setSlackAlertsEnabled(request.getSlackAlertsEnabled());
            }
            if (request.getAnomalyThreshold() != null) {
                setting.setAnomalyThreshold(request.getAnomalyThreshold());
            }
            if (request.getCriticalThreshold() != null) {
                setting.setCriticalThreshold(request.getCriticalThreshold());
            }
            
            setting.setUpdatedAt(LocalDateTime.now());
            
            SystemSetting saved = systemSettingRepository.save(setting);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating system settings: " + e.getMessage());
        }
    }
}
