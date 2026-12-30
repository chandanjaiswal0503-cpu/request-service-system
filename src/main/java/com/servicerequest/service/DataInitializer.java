package com.servicerequest.service;

import com.servicerequest.model.User;
import com.servicerequest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds a default administrator account and a default user account
 * on application startup if the database is empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Override
    public void run(String... args) throws Exception {
        // Seed default admin if no users exist
        if (userRepository.count() == 0) {
            // Create Default Admin
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setEmail("admin@system.com");
            admin.setFullName("System Administrator");
            admin.setDepartment("IT Infrastructure");
            admin.setPhone("+1-555-0199");
            userService.createAdminUser(admin);
            System.out.println(">>> SEED: Created default administrator account (admin / admin123)");

            // Create Default User
            User user = new User();
            user.setUsername("user");
            user.setPassword("user123");
            user.setEmail("user@test.com");
            user.setFullName("John Doe");
            user.setDepartment("Human Resources");
            user.setPhone("+1-555-0100");
            userService.registerUser(user);
            System.out.println(">>> SEED: Created default user account (user / user123)");
        }
    }
}
