package com.servicerequest.controller;

import com.servicerequest.model.ServiceRequest;
import com.servicerequest.model.User;
import com.servicerequest.service.ServiceRequestService;
import com.servicerequest.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Controller handling Admin Dashboard operations, request allocation, status controls, user records CRUD.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ServiceRequestService requestService;

    /**
     * Dashboard Overview: displays KPI stats cards and recent requests feed.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Map<String, Long> stats = requestService.getDashboardStats();
        List<ServiceRequest> recent = requestService.getRecentRequests();

        model.addAttribute("stats", stats);
        model.addAttribute("recentRequests", recent);
        model.addAttribute("totalUsers", userService.countUsers());

        return "admin/dashboard";
    }

    /**
     * Full tickets table view with filters, assignment panel, status changing.
     */
    @GetMapping("/requests")
    public String viewRequests(@RequestParam(value = "status", required = false) String statusStr,
                               Model model) {
        List<ServiceRequest> list;
        if (statusStr != null && !statusStr.isBlank()) {
            try {
                ServiceRequest.Status status = ServiceRequest.Status.valueOf(statusStr.toUpperCase());
                list = requestService.getRequestsByStatus(status);
                model.addAttribute("selectedStatus", statusStr);
            } catch (IllegalArgumentException e) {
                list = requestService.getAllRequests();
            }
        } else {
            list = requestService.getAllRequests();
        }

        // Fetch all staff users (can act as mock personnel options)
        List<User> usersList = userService.getAllUsers();

        model.addAttribute("requests", list);
        model.addAttribute("staffUsers", usersList);
        return "admin/requests";
    }

    /**
     * Allocate ticket assignment. Automatically transitions request to IN_PROGRESS.
     */
    @PostMapping("/request/assign")
    public String assignRequest(@RequestParam("requestId") String requestId,
                                @RequestParam("assignedTo") String assignedTo,
                                RedirectAttributes redirectAttributes) {
        try {
            requestService.assignRequest(requestId, assignedTo);
            redirectAttributes.addFlashAttribute("successMsg", "Request assigned successfully to " + assignedTo);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to assign request: " + e.getMessage());
        }
        return "redirect:/admin/requests";
    }

    /**
     * Update request status manually.
     */
    @PostMapping("/request/status")
    public String updateStatus(@RequestParam("requestId") String requestId,
                               @RequestParam("status") String statusStr,
                               @RequestParam(value = "adminNote", required = false) String adminNote,
                               RedirectAttributes redirectAttributes) {
        try {
            ServiceRequest.Status status = ServiceRequest.Status.valueOf(statusStr.toUpperCase());
            requestService.updateStatus(requestId, status, adminNote);
            redirectAttributes.addFlashAttribute("successMsg", "Request status updated to " + status);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to update status: " + e.getMessage());
        }
        return "redirect:/admin/requests";
    }

    /**
     * Delete request document.
     */
    @PostMapping("/request/delete")
    public String deleteRequest(@RequestParam("requestId") String requestId,
                                RedirectAttributes redirectAttributes) {
        try {
            requestService.deleteRequest(requestId);
            redirectAttributes.addFlashAttribute("successMsg", "Request deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to delete request: " + e.getMessage());
        }
        return "redirect:/admin/requests";
    }

    // ==================== User Management (CRUD) ====================

    /**
     * List all system accounts.
     */
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        if (!model.containsAttribute("newUser")) {
            model.addAttribute("newUser", new User());
        }
        return "admin/users";
    }

    /**
     * Save user additions or updates.
     */
    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute("newUser") User user,
                           @RequestParam(value = "adminRole", required = false) String adminRole,
                           RedirectAttributes redirectAttributes) {
        try {
            if (adminRole != null && !adminRole.isBlank()) {
                user.setRoles(List.of(adminRole));
            } else if (user.getRoles() == null || user.getRoles().isEmpty()) {
                user.setRoles(List.of("ROLE_USER"));
            }

            userService.saveUser(user);
            redirectAttributes.addFlashAttribute("successMsg", "User account processed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Operation failed: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    /**
     * Remove user account.
     */
    @PostMapping("/users/delete")
    public String deleteUser(@RequestParam("userId") String userId,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(userId);
            redirectAttributes.addFlashAttribute("successMsg", "User account removed.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to remove user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    // ==================== CSV Report Download (Mock Button handler) ====================

    /**
     * Export all tickets in simple CSV report.
     */
    @GetMapping("/report")
    @ResponseBody
    public ResponseEntity<byte[]> downloadReport() {
        List<ServiceRequest> requests = requestService.getAllRequests();

        StringBuilder csv = new StringBuilder();
        csv.append("Request ID,Title,Category,Status,Priority,Created Date,User Name,User Email,Assigned To,Admin Notes\n");

        for (ServiceRequest r : requests) {
            csv.append(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                    r.getId(),
                    r.getTitle().replace("\"", "\"\""),
                    r.getCategory() != null ? r.getCategory().replace("\"", "\"\"") : "",
                    r.getStatus(),
                    r.getPriority(),
                    r.getCreatedDate(),
                    r.getUserName() != null ? r.getUserName().replace("\"", "\"\"") : "",
                    r.getUserEmail(),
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
