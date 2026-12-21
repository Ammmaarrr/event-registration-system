package com.university.event.session;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Session management module: knows which sessions exist, nothing about registrations. */
public class SessionManager {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public void addSession(Session session) {
        if (sessions.putIfAbsent(session.getId(), session) != null) {
            throw new IllegalArgumentException("Session already exists: " + session.getId());
        }
    }

    public Optional<Session> find(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public Collection<Session> all() {
        return sessions.values();
    }
}
