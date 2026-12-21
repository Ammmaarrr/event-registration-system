package com.university.event.participant;

/**
 * A person who wants to attend sessions at the conference.
 * Immutable and validated on construction so the rest of the system can trust it.
 */
public record Participant(String id, String name, String email) {

    public Participant {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Participant id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Participant name must not be blank");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Participant email is invalid: " + email);
        }
    }
}
