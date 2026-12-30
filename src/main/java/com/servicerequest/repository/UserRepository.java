package com.servicerequest.repository;

import com.servicerequest.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * MongoDB repository for the 'users' collection.
 * Extends MongoRepository to inherit standard CRUD operations.
 * Spring Data automatically generates implementations at runtime.
 */
@Repository
public interface UserRepository extends MongoRepository<User, String> {

    /**
     * Find a user by their username (used by Spring Security for authentication).
     * @param username the login username
     * @return Optional<User> — empty if not found
     */
    Optional<User> findByUsername(String username);

    /**
     * Find a user by their email address (used during registration to detect duplicates).
     * @param email the user's email
     * @return Optional<User>
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a username already exists (prevents duplicate registration).
     */
    boolean existsByUsername(String username);

    /**
     * Check if an email already exists.
     */
    boolean existsByEmail(String email);
}
