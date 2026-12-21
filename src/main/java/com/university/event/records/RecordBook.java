package com.university.event.records;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/** Registration records module: append-only, safe to call from many threads. */
public class RecordBook {

    private final List<RegistrationRecord> records = new CopyOnWriteArrayList<>();
    private final AtomicLong sequence = new AtomicLong();

    public RegistrationRecord add(String participantId, String sessionId) {
        String id = String.format("REC-%05d", sequence.incrementAndGet());
        RegistrationRecord record = new RegistrationRecord(id, participantId, sessionId, Instant.now());
        records.add(record);
        return record;
    }

    public List<RegistrationRecord> all() {
        return List.copyOf(records);
    }

    public long countForSession(String sessionId) {
        return records.stream().filter(r -> r.sessionId().equals(sessionId)).count();
    }
}
