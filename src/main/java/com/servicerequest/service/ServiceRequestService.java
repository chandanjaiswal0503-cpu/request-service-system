package com.servicerequest.service;

import com.servicerequest.model.ServiceRequest;
import com.servicerequest.model.ServiceRequest.Status;
import com.servicerequest.repository.ServiceRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Business logic layer for Service Request management.
 * Handles creation, status transitions, assignment, and analytics aggregation.
 */
@Service
public class ServiceRequestService {

    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    // ==================== Create ====================

    /**
     * Submit a new service request. Status defaults to PENDING.
     * Timestamps are set automatically.
     *
     * @param request pre-populated ServiceRequest from the form
     * @return persisted ServiceRequest with generated ID
     */
    public ServiceRequest createRequest(ServiceRequest request) {
        request.setStatus(Status.PENDING);
        request.setCreatedDate(LocalDateTime.now());
        request.setUpdatedDate(LocalDateTime.now());
        return serviceRequestRepository.save(request);
    }

    // ==================== Read ====================

    /** Get all requests, newest first. */
    public List<ServiceRequest> getAllRequests() {
        return serviceRequestRepository.findAllByOrderByCreatedDateDesc();
    }

    /** Get all requests for a specific user, newest first. */
    public List<ServiceRequest> getRequestsByUser(String userId) {
        return serviceRequestRepository.findByUserIdOrderByCreatedDateDesc(userId);
    }

    /** Get requests by lifecycle status. */
    public List<ServiceRequest> getRequestsByStatus(Status status) {
        return serviceRequestRepository.findByStatus(status);
    }

    /** Find a single request by ID. */
    public Optional<ServiceRequest> findById(String id) {
        return serviceRequestRepository.findById(id);
    }

    // ==================== Update ====================

    /**
     * Admin: assign a service request to a personnel member and
     * automatically transition it to IN_PROGRESS.
     *
     * @param requestId  the MongoDB ID of the request
     * @param assignedTo username/name of the service person
     */
    public ServiceRequest assignRequest(String requestId, String assignedTo) {
        ServiceRequest request = serviceRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + requestId));

        request.setAssignedTo(assignedTo);
        request.setStatus(Status.IN_PROGRESS);
        request.setUpdatedDate(LocalDateTime.now());

        return serviceRequestRepository.save(request);
    }

    /**
     * Admin: update the status of a request.
     * Also saves an optional admin note.
     *
     * @param requestId the ID of the request
     * @param newStatus the target status
     * @param adminNote optional resolution comment
     */
    public ServiceRequest updateStatus(String requestId, Status newStatus, String adminNote) {
        ServiceRequest request = serviceRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + requestId));

        request.setStatus(newStatus);
        request.setUpdatedDate(LocalDateTime.now());
        if (adminNote != null && !adminNote.isBlank()) {
            request.setAdminNote(adminNote);
        }

        return serviceRequestRepository.save(request);
    }

    /**
     * Delete a service request by ID (admin operation).
     */
    public void deleteRequest(String id) {
        serviceRequestRepository.deleteById(id);
    }

    // ==================== Analytics / Dashboard Stats ====================

    /**
     * Aggregate counts for the admin dashboard statistics cards.
     * Returns a Map with keys: total, pending, inProgress, resolved.
     */
    public Map<String, Long> getDashboardStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total",      serviceRequestRepository.count());
        stats.put("pending",    serviceRequestRepository.countByStatus(Status.PENDING));
        stats.put("inProgress", serviceRequestRepository.countByStatus(Status.IN_PROGRESS));
        stats.put("resolved",   serviceRequestRepository.countByStatus(Status.RESOLVED));
        return stats;
    }

    /**
     * Get the 5 most recently updated requests for the admin activity feed.
     */
    public List<ServiceRequest> getRecentRequests() {
        List<ServiceRequest> all = serviceRequestRepository.findAllByOrderByCreatedDateDesc();
        return all.size() > 5 ? all.subList(0, 5) : all;
    }
}
