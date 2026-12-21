package com.university.event.registration;

public record RegistrationResult(String participantId, String sessionId, RegistrationStatus status) {

    public boolean isConfirmed() {
        return status == RegistrationStatus.CONFIRMED;
    }
}
