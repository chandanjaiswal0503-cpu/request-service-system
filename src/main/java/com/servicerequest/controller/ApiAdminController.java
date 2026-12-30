package com.servicerequest.controller;

import com.servicerequest.model.ServiceRequest;
import com.servicerequest.model.User;
import com.servicerequest.service.ServiceRequestService;
import com.servicerequest.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class ApiAdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ServiceRequestService requestService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardData() {
        Map<String, Object> data = new HashMap<>();
        data.put("stats", requestService.getDashboardStats());
        data.put("recentRequests", requestService.getRecentRequests());
        data.put("totalUsers", userService.countUsers());
        return ResponseEntity.ok(data);
    }

    @GetMapping("/requests")
    public ResponseEntity<?> getRequests(@RequestParam(value = "status", required = false) String statusStr) {
        List<ServiceRequest> list;
        if (statusStr != null && !statusStr.isBlank() && !statusStr.equalsIgnoreCase("ALL")) {
            try {
                ServiceRequest.Status status = ServiceRequest.Status.valueOf(statusStr.toUpperCase());
                list = requestService.getRequestsByStatus(status);
            } catch (IllegalArgumentException e) {
                list = requestService.getAllRequests();
            }
        } else {
            list = requestService.getAllRequests();
        }
        return ResponseEntity.ok(list);
    }

    @PostMapping("/requests/assign")
    public ResponseEntity<?> assignRequest(@RequestBody Map<String, String> payload) {
        String requestId = payload.get("requestId");
        String assignedTo = payload.get("assignedTo");

        if (requestId == null || assignedTo == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "requestId and assignedTo are required");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            ServiceRequest request = requestService.assignRequest(requestId, assignedTo);
            return ResponseEntity.ok(request);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/requests/status")
    public ResponseEntity<?> updateStatus(@RequestBody Map<String, String> payload) {
        String requestId = payload.get("requestId");
        String statusStr = payload.get("status");
        String adminNote = payload.get("adminNote");

        if (requestId == null || statusStr == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "requestId and status are required");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            ServiceRequest.Status status = ServiceRequest.Status.valueOf(statusStr.toUpperCase());
            ServiceRequest request = requestService.updateStatus(requestId, status, adminNote);
            return ResponseEntity.ok(request);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/requests/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable("id") String id) {
        try {
            requestService.deleteRequest(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Request deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        List<User> users = userService.getAllUsers();
        // Remove password hashes from response
        for (User u : users) {
            u.setPassword(null);
        }
        return ResponseEntity.ok(users);
    }

    @PostMapping("/users")
    public ResponseEntity<?> saveUser(@RequestBody User user) {
        try {
            if (user.getRoles() == null || user.getRoles().isEmpty()) {
                user.setRoles(List.of("ROLE_USER"));
            }
            User saved = userService.saveUser(user);
            saved.setPassword(null);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable("id") String id) {
        try {
            userService.deleteUser(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "User deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/report")
    public ResponseEntity<byte[]> downloadReport() {
        List<ServiceRequest> requests = requestService.getAllRequests();

        StringBuilder csv = new StringBuilder();
        csv.append("Request ID,Title,Category,Status,Priority,Created Date,User Name,User Email,Assigned To,Admin Notes\n");

        for (ServiceRequest r : requests) {
            csv.append(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                    r.getId(),
                    r.getTitle() != null ? r.getTitle().replace("\"", "\"\"") : "",
                    r.getCategory() != null ? r.getCategory().replace("\"", "\"\"") : "",
                    r.getStatus(),
                    r.getPriority(),
                    r.getCreatedDate(),
                    r.getUserName() != null ? r.getUserName().replace("\"", "\"\"") : "",
                    r.getUserEmail() != null ? r.getUserEmail().replace("\"", "\"\"") : "",
                    r.getAssignedTo() != null ? r.getAssignedTo().replace("\"", "\"\"") : "",
                    r.getAdminNote() != null ? r.getAdminNote().replace("\"", "\"\"") : ""
            ));
        }

        byte[] fileBytes = csv.toString().getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=service_requests_report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(fileBytes);
    }
}
