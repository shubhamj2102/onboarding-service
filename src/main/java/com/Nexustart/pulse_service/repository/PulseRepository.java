package com.Nexustart.pulse_service.repository;

import com.Nexustart.pulse_service.entities.PulseResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PulseRepository extends JpaRepository<PulseResponse, String> {

    // 1. Find all responses for a specific user
    List<PulseResponse> findByUserIdOrderBySubmittedAtDesc(String userId);

    // 2. Find all NEGATIVE responses (to show in Admin Alert Dashboard)
    List<PulseResponse> findByDetectedEmotion(String emotion);

    // 3. Custom Query: Get average sentiment for a specific project
    // This helps the manager see if the whole project team is unhappy
    @Query("SELECT r FROM PulseResponse r WHERE r.user.projectId = :projectId")
    List<PulseResponse> findAllByProjectId(@Param("projectId") String projectId);

    // 4. Count emotions to build a Pie Chart on the frontend
    long countByDetectedEmotion(String emotion);

    List<PulseResponse> findByUserIdAndSubmittedAtAfter(String userId, LocalDateTime timestamp);
    // Finds if the user already answered THIS question since the last reset
    Optional<PulseResponse> findByUserIdAndPulseQuestionIdAndSubmittedAtAfter(
            String userId, String questionId, LocalDateTime timestamp);
}