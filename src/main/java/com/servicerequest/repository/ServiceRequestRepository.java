package com.servicerequest.repository;

import com.servicerequest.model.ServiceRequest;
import com.servicerequest.model.ServiceRequest.Status;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * MongoDB repository for the 'serviceRequests' collection.
 * Provides CRUD + custom query methods for filtering by status, user, and assignee.
 */
@Repository
public interface ServiceRequestRepository extends MongoRepository<ServiceRequest, String> {

    /**
     * Fetch all requests created by a specific user.
     * Used on the User Dashboard to show "my requests".
     * @param userId the MongoDB ObjectId (as String) of the creator
     */
    List<ServiceRequest> findByUserId(String userId);

    /**
     * Fetch all requests with a specific lifecycle status.
     * Used by Admin Dashboard for filtering.
     * @param status PENDING, IN_PROGRESS, or RESOLVED
     */
    List<ServiceRequest> findByStatus(Status status);

    /**
     * Fetch all requests assigned to a specific service person.
     * @param assignedTo username of the service personnel
     */
    List<ServiceRequest> findByAssignedTo(String assignedTo);

    /**
     * Count how many requests exist for each status — used for dashboard stats.
     */
    long countByStatus(Status status);

    /**
     * Fetch requests ordered by creation date descending (newest first).
     */
    List<ServiceRequest> findAllByOrderByCreatedDateDesc();

    /**
     * Fetch a user's requests ordered by creation date descending.
     */
    List<ServiceRequest> findByUserIdOrderByCreatedDateDesc(String userId);
}
