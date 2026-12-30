package com.servicerequest.controller;

import com.servicerequest.model.ServiceRequest;
import com.servicerequest.model.User;
import com.servicerequest.service.ServiceRequestService;
import com.servicerequest.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller for handles request-submission and profile dashboards for logged-in Customers.
 */
@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ServiceRequestService requestService;

    // Helper to retrieve logged-in User detail
    private User getLoggedInUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return userService.findByUsername(auth.getName()).orElse(null);
        }
        return null;
    }

    /**
     * Customer Dashboard: Displays personal submitted tickets and the "New Ticket" form.
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User currentUser = getLoggedInUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        List<ServiceRequest> userRequests = requestService.getRequestsByUser(currentUser.getId());
        model.addAttribute("requests", userRequests);
        model.addAttribute("currentUser", currentUser);

        // Blank template for form bindings
        if (!model.containsAttribute("serviceRequest")) {
            ServiceRequest blankRequest = new ServiceRequest();
            blankRequest.setPriority(ServiceRequest.Priority.MEDIUM);
            model.addAttribute("serviceRequest", blankRequest);
        }

        return "user/dashboard";
    }

    /**
     * Submits a new ticket form.
     */
    @PostMapping("/request/new")
    public String createRequest(@Valid @ModelAttribute("serviceRequest") ServiceRequest request,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        User currentUser = getLoggedInUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            // Keep validation error context during redirect
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.serviceRequest", result);
            redirectAttributes.addFlashAttribute("serviceRequest", request);
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to submit request. Please check inputs.");
            return "redirect:/user/dashboard";
        }

        // Attach owner references
        request.setUserId(currentUser.getId());
        request.setUserEmail(currentUser.getEmail());
        request.setUserName(currentUser.getFullName());

        requestService.createRequest(request);
        redirectAttributes.addFlashAttribute("successMsg", "Request submitted successfully!");

        return "redirect:/user/dashboard";
    }

    /**
     * Display personal Profile settings page.
     */
    @GetMapping("/profile")
    public String profile(Model model) {
        User currentUser = getLoggedInUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", currentUser);
        return "user/profile";
    }

    /**
     * Submit Profile details update.
     */
    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute("user") User updatedUser,
                                RedirectAttributes redirectAttributes) {
        User currentUser = getLoggedInUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            userService.updateProfile(currentUser.getId(), updatedUser);
            redirectAttributes.addFlashAttribute("successMsg", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to update profile: " + e.getMessage());
        }

        return "redirect:/user/profile";
    }
}
