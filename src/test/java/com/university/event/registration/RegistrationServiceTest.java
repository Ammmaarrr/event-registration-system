package com.university.event.registration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.university.event.participant.Participant;
import com.university.event.records.RecordBook;
import com.university.event.session.Session;
import com.university.event.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RegistrationServiceTest {

    private RecordBook recordBook;
    private RegistrationService service;

    @BeforeEach
    void setUp() {
        SessionManager sessions = new SessionManager();
        sessions.addSession(new Session("S1", "Concurrency in Java", 2));
        recordBook = new RecordBook();
        service = new RegistrationService(sessions, recordBook);
    }

    private static Participant person(int n) {
        return new Participant("P" + n, "Person " + n, "p" + n + "@uni.edu");
    }

    @Test
    void validRegistrationIsConfirmedAndRecorded() {
        RegistrationResult result = service.register(person(1), "S1");
        assertTrue(result.isConfirmed());
        assertEquals(1, recordBook.countForSession("S1"));
    }

    @Test
    void duplicateRegistrationIsRejectedAndNotRecordedTwice() {
        service.register(person(1), "S1");
        RegistrationResult second = service.register(person(1), "S1");
        assertEquals(RegistrationStatus.DUPLICATE, second.status());
        assertEquals(1, recordBook.countForSession("S1"));
    }

    @Test
    void registrationBeyondCapacityIsRejected() {
        service.register(person(1), "S1");
        service.register(person(2), "S1");
        RegistrationResult third = service.register(person(3), "S1");
        assertEquals(RegistrationStatus.SESSION_FULL, third.status());
        assertEquals(2, recordBook.countForSession("S1"));
    }

    @Test
    void unknownSessionIsReported() {
        RegistrationResult result = service.register(person(1), "NOPE");
        assertEquals(RegistrationStatus.UNKNOWN_SESSION, result.status());
        assertTrue(recordBook.all().isEmpty());
    }

    @Test
    void sameParticipantCanJoinDifferentSessions() {
        SessionManager sessions = new SessionManager();
        sessions.addSession(new Session("A", "A", 5));
        sessions.addSession(new Session("B", "B", 5));
        RegistrationService svc = new RegistrationService(sessions, new RecordBook());
        assertTrue(svc.register(person(1), "A").isConfirmed());
        assertTrue(svc.register(person(1), "B").isConfirmed());
    }
}
