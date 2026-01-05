package com.Nexustart.onboarding_service.repository;

import com.Nexustart.onboarding_service.entities.User;
import com.Nexustart.onboarding_service.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    /**
     * Finds all users whose status is NOT the one provided.
     * Useful for excluding DEACTIVATED or ARCHIVED users from pulse checks.
     */
    List<User> findByStatusNot(UserStatus status);

    // Optional: Find all users currently in a specific stage
    List<User> findByStatus(UserStatus status);
}
