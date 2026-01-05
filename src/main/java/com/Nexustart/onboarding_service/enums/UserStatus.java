package com.Nexustart.onboarding_service.enums;

public enum UserStatus {
    OFFER_ACCEPTED,  // Initial state after signing offer
    JOINED,          // Once they have their official email
    PROBATION_COMPLETED,
    DEACTIVATED     // If they leave the company
}