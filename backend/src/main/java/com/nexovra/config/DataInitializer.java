package com.nexovra.config;

import com.nexovra.entity.User;
import com.nexovra.entity.SystemSetting;
import com.nexovra.repository.UserRepository;
import com.nexovra.repository.SystemSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SystemSettingRepository systemSettingRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Seed default administrator if users table is empty
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setName("Admin User");
            admin.setEmail("admin@nexovra.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
            System.out.println("Seeded default admin user: admin@nexovra.com / admin123");
        }

        // Seed default system settings if settings table is empty
        if (systemSettingRepository.count() == 0) {
            SystemSetting setting = new SystemSetting();
            setting.setEmailAlertsEnabled(true);
            setting.setSlackAlertsEnabled(true);
            setting.setAnomalyThreshold(-0.5);
            setting.setCriticalThreshold(-0.8);
            setting.setCreatedAt(LocalDateTime.now());
            setting.setUpdatedAt(LocalDateTime.now());
            systemSettingRepository.save(setting);
            System.out.println("Seeded default system settings.");
        }
    }
}
