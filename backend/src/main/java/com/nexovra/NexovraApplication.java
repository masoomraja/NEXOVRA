package com.nexovra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NexovraApplication {
    public static void main(String[] args) {
        SpringApplication.run(NexovraApplication.class, args);
    }
}