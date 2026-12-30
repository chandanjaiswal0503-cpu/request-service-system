package com.servicerequest.controller;

import com.servicerequest.model.ServiceRequest;
import com.servicerequest.model.User;
import com.servicerequest.service.ServiceRequestService;
import com.servicerequest.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class ApiUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ServiceRequestService requestService;

    private User getLoggedInUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            return userService.findByUsername(auth.getName()).orElse(null);
        }
        return null;
    }

    @GetMapping("/requests")
    public ResponseEntity<?> getMyRequests() {
        User currentUser = getLoggedInUser();
        if (currentUser == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        List<ServiceRequest> userRequests = requestService.getRequestsByUser(currentUser.getId());
        return ResponseEntity.ok(userRequests);
    }

    @PostMapping("/requests")
    public ResponseEntity<?> createRequest(@Valid @RequestBody ServiceRequest request) {
        User currentUser = getLoggedInUser();
        if (currentUser == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        request.setUserId(currentUser.getId());
        request.setUserEmail(currentUser.getEmail());
        request.setUserName(currentUser.getFullName());

        ServiceRequest saved = requestService.createRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        User currentUser = getLoggedInUser();
        if (currentUser == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("id", currentUser.getId());
        response.put("username", currentUser.getUsername());
        response.put("email", currentUser.getEmail());
        response.put("fullName", currentUser.getFullName());
        response.put("phone", currentUser.getPhone());
        response.put("department", currentUser.getDepartment());
        response.put("roles", currentUser.getRoles());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody User updatedUser) {
        User currentUser = getLoggedInUser();
        if (currentUser == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        try {
            User saved = userService.updateProfile(currentUser.getId(), updatedUser);
            Map<String, Object> response = new HashMap<>();
            response.put("id", saved.getId());
            response.put("username", saved.getUsername());
            response.put("email", saved.getEmail());
            response.put("fullName", saved.getFullName());
            response.put("phone", saved.getPhone());
            response.put("department", saved.getDepartment());
            response.put("roles", saved.getRoles());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> payload) {
        User currentUser = getLoggedInUser();
        if (currentUser == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Unauthorized");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        String oldPassword = payload.get("oldPassword");
        String newPassword = payload.get("newPassword");

        if (oldPassword == null || newPassword == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Old and new password are required");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            userService.changePassword(currentUser.getId(), oldPassword, newPassword);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Password updated successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
