package com.Nexustart.onboarding_service.repository;



import com.Nexustart.onboarding_service.entities.PulseQuestion;
import com.Nexustart.onboarding_service.enums.QuestionType;
import com.Nexustart.onboarding_service.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PulseQuestionRepository extends JpaRepository<PulseQuestion, String> {

    /**
     * Finds questions for a specific onboarding stage,
     * filtered by active status and sorted by sequence.
     */
    List<PulseQuestion> findByTargetStatusAndIsActiveTrueOrderBySequenceOrderAsc(UserStatus status);

    // Optional: Useful for Admin to see all questions for a status (including inactive ones)
    List<PulseQuestion> findByTargetStatusOrderBySequenceOrderAsc(UserStatus status);

    @Query("SELECT q FROM PulseQuestion q WHERE " +
            "(:type IS NULL OR q.questionType = :type) AND " +
            "(:status IS NULL OR q.targetStatus = :status) AND " +
            "(:active IS NULL OR q.isActive = :active) " +
            "ORDER BY q.sequenceOrder ASC")
    List<PulseQuestion> findWithFilters(
            @Param("type") QuestionType type,
            @Param("status") UserStatus status,
            @Param("active") Boolean active);
}