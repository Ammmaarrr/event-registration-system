package com.university.event.registration;

import com.university.event.participant.Participant;
import com.university.event.records.RecordBook;
import com.university.event.session.Session;
import com.university.event.session.SessionManager;
import java.util.Optional;

/** Participant registration module. Depends on the other two modules only through their public methods. */
public class RegistrationService {

    private final SessionManager sessions;
    private final RecordBook recordBook;

    public RegistrationService(SessionManager sessions, RecordBook recordBook) {
        this.sessions = sessions;
        this.recordBook = recordBook;
    }

    public RegistrationResult register(Participant participant, String sessionId) {
        Optional<Session> found = sessions.find(sessionId);
        if (found.isEmpty()) {
            return new RegistrationResult(participant.id(), sessionId, RegistrationStatus.UNKNOWN_SESSION);
        }
        RegistrationStatus status = switch (found.get().reserve(participant.id())) {
            case RESERVED -> RegistrationStatus.CONFIRMED;
            case DUPLICATE -> RegistrationStatus.DUPLICATE;
            case FULL -> RegistrationStatus.SESSION_FULL;
        };
        if (status == RegistrationStatus.CONFIRMED) {
            recordBook.add(participant.id(), sessionId);
        }
        return new RegistrationResult(participant.id(), sessionId, status);
    }
}
