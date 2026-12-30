package com.servicerequest.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * MongoDB Document model for the 'serviceRequests' collection.
 * Represents a single service/support ticket created by a user.
 */
@Document(collection = "serviceRequests")
public class ServiceRequest {

    // ==================== Status Enum ====================

    /**
     * Lifecycle states of a service request.
     */
    public enum Status {
        PENDING,      // Newly submitted, awaiting admin action
        IN_PROGRESS,  // Assigned to a service person, work started
        RESOLVED      // Work completed and closed
    }

    // ==================== Priority Enum ====================

    public enum Priority {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }

    // ==================== Fields ====================

    /** MongoDB ObjectId */
    @Id
    private String id;

    /** Short, descriptive title of the issue */
    @NotBlank(message = "Title is required")
    @Size(min = 5, max = 150, message = "Title must be between 5 and 150 characters")
    private String title;

    /** Detailed description of the problem */
    @NotBlank(message = "Description is required")
    @Size(min = 10, message = "Description must be at least 10 characters")
    private String description;

    /** Current lifecycle status of the request */
    private Status status = Status.PENDING;

    /** Importance level set at creation */
    private Priority priority = Priority.MEDIUM;

    /** Category / type of service (e.g., IT, Maintenance, HR) */
    private String category;

    /** ISO timestamp of when the request was submitted */
    private LocalDateTime createdDate;

    /** ISO timestamp of last status update */
    private LocalDateTime updatedDate;

    /** Username or name of the service personnel this is assigned to */
    private String assignedTo;

    /**
     * MongoDB ObjectId (as String) of the User who created this request.
     * Used for filtering — "show only my requests".
     */
    private String userId;

    /** Email of the creator — kept denormalized for quick display */
    private String userEmail;

    /** Display name of the creator */
    private String userName;

    /** Optional admin note / resolution comment */
    private String adminNote;

    // ==================== Constructors ====================

    public ServiceRequest() {}

    public ServiceRequest(String title, String description, Priority priority,
                          String category, String userId, String userEmail, String userName) {
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.category    = category;
        this.userId      = userId;
        this.userEmail   = userEmail;
        this.userName    = userName;
        this.status      = Status.PENDING;
        this.createdDate = LocalDateTime.now();
        this.updatedDate = LocalDateTime.now();
    }

    // ==================== Getters & Setters ====================

    public String getId()                           { return id; }
    public void setId(String id)                   { this.id = id; }

    public String getTitle()                        { return title; }
    public void setTitle(String title)             { this.title = title; }

    public String getDescription()                  { return description; }
    public void setDescription(String desc)        { this.description = desc; }

    public Status getStatus()                       { return status; }
    public void setStatus(Status status)           {
        this.status      = status;
        this.updatedDate = LocalDateTime.now();
    }

    public Priority getPriority()                   { return priority; }
    public void setPriority(Priority priority)     { this.priority = priority; }

    public String getCategory()                     { return category; }
    public void setCategory(String category)       { this.category = category; }

    public LocalDateTime getCreatedDate()           { return createdDate; }
    public void setCreatedDate(LocalDateTime d)    { this.createdDate = d; }

    public LocalDateTime getUpdatedDate()           { return updatedDate; }
    public void setUpdatedDate(LocalDateTime d)    { this.updatedDate = d; }

    public String getAssignedTo()                   { return assignedTo; }
    public void setAssignedTo(String assignedTo)   {
        this.assignedTo  = assignedTo;
        this.updatedDate = LocalDateTime.now();
    }

    public String getUserId()                       { return userId; }
    public void setUserId(String userId)           { this.userId = userId; }

    public String getUserEmail()                    { return userEmail; }
    public void setUserEmail(String userEmail)     { this.userEmail = userEmail; }

    public String getUserName()                     { return userName; }
    public void setUserName(String userName)       { this.userName = userName; }

    public String getAdminNote()                    { return adminNote; }
    public void setAdminNote(String adminNote)     { this.adminNote = adminNote; }
}
