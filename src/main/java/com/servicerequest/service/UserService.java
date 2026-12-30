package com.servicerequest.service;

import com.servicerequest.model.User;
import com.servicerequest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Business logic layer for User management.
 * Handles registration, profile updates, and admin CRUD operations.
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ==================== Registration ====================

    /**
     * Register a new user account with ROLE_USER.
     * Validates uniqueness of username/email before saving.
     * Password is BCrypt-hashed before persisting.
     *
     * @param user the User object populated from the registration form
     * @throws IllegalArgumentException if username or email already exists
     */
    public User registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username '" + user.getUsername() + "' is already taken.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email '" + user.getEmail() + "' is already registered.");
        }

        // Hash the plain-text password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // Assign default role
        user.setRoles(List.of("ROLE_USER"));
        user.setCreatedDate(LocalDateTime.now());
        user.setActive(true);

        return userRepository.save(user);
    }

    /**
     * Create an admin user programmatically (used by DataInitializer seed).
     */
    public User createAdminUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(List.of("ROLE_ADMIN"));
        user.setCreatedDate(LocalDateTime.now());
        user.setActive(true);
        return userRepository.save(user);
    }

    // ==================== Profile Management ====================

    /**
     * Update a user's editable profile fields (fullName, email, phone, department).
     * Username and password are NOT changed here.
     *
     * @param userId  the ID of the user to update
     * @param updated DTO containing new values
     */
    public User updateProfile(String userId, User updated) {
        User existing = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Only update allowed fields
        if (updated.getFullName() != null)   existing.setFullName(updated.getFullName());
        if (updated.getEmail()    != null)   existing.setEmail(updated.getEmail());
        if (updated.getPhone()    != null)   existing.setPhone(updated.getPhone());
        if (updated.getDepartment() != null) existing.setDepartment(updated.getDepartment());

        return userRepository.save(existing);
    }

    /**
     * Change a user's password (requires old password verification).
     */
    public void changePassword(String userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // ==================== Admin CRUD ====================

    /** Return all users (admin only). */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /** Find a user by ID. */
    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    /** Find a user by username. */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Admin: save or update a user record directly.
     * If password field is blank, keep the existing hash.
     */
    public User saveUser(User user) {
        if (user.getId() != null) {
            // Update — preserve password if not changed
            User existing = userRepository.findById(user.getId()).orElse(user);
            if (user.getPassword() == null || user.getPassword().isBlank()) {
                user.setPassword(existing.getPassword());
            } else {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
        }
        return userRepository.save(user);
    }

    /** Admin: delete a user by ID. */
    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }

    /** Count total users. */
    public long countUsers() {
        return userRepository.count();
    }
}
