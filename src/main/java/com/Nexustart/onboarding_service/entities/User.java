package com.Nexustart.onboarding_service.entities;

import com.Nexustart.onboarding_service.enums.UserRole;
import com.Nexustart.onboarding_service.enums.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String displayName;

    // Email used during the offer letter stage
    @Column(unique = true, nullable = false)
    private String personalEmail;

    // Set once the candidate officially joins
    @Column(unique = true)
    private String officialEmail;

    private String password; // Hashed password

    @Enumerated(EnumType.STRING)
    private UserRole role; // e.g., CANDIDATE, TECH_LEAD, ADMIN

    @Enumerated(EnumType.STRING)
    private UserStatus status; // e.g., OFFER_ACCEPTED, JOINED, DEACTIVATED

    // The project the user is currently assigned to
    private String projectId;

    // Helper method to get active email
    public String getActiveEmail() {
        return (officialEmail != null) ? officialEmail : personalEmail;
    }
}