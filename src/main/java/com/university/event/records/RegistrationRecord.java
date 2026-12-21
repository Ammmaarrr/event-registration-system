package com.university.event.records;

import java.time.Instant;

/** One confirmed registration, kept as an immutable audit entry. */
public record RegistrationRecord(String recordId, String participantId, String sessionId, Instant registeredAt) {
}
