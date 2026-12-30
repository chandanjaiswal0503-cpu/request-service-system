package com.servicerequest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Service & Request Tracking System application.
 * 
 * @SpringBootApplication enables:
 *   - @Configuration: marks this class as a config source
 *   - @EnableAutoConfiguration: enables Spring Boot auto-config
 *   - @ComponentScan: scans all sub-packages for Spring beans
 */
@SpringBootApplication
public class ServiceRequestApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceRequestApplication.class, args);
    }
}
