package com.university.event.processing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.university.event.participant.Participant;
import com.university.event.records.RecordBook;
import com.university.event.registration.RegistrationResult;
import com.university.event.registration.RegistrationService;
import com.university.event.registration.RegistrationStatus;
import com.university.event.session.Session;
import com.university.event.session.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class RegistrationProcessorTest {

    private static Participant person(int n) {
        return new Participant("P" + n, "Person " + n, "p" + n + "@uni.edu");
    }

    @Test
    void capacityIsNeverExceededUnderHeavyConcurrency() throws Exception {
        SessionManager sessions = new SessionManager();
        Session session = new Session("S1", "Hot topic", 20);
        sessions.addSession(session);
        RecordBook book = new RecordBook();

        List<CompletableFuture<RegistrationResult>> futures = new ArrayList<>();
        try (RegistrationProcessor processor = new RegistrationProcessor(new RegistrationService(sessions, book), 8, 64)) {
            ExecutorService producers = Executors.newFixedThreadPool(6);
            List<CompletableFuture<RegistrationResult>> shared = java.util.Collections.synchronizedList(futures);
            for (int i = 1; i <= 300; i++) {
                final int n = i;
                producers.execute(() -> shared.add(processor.submit(person(n), "S1")));
            }
            producers.shutdown();
            assertTrue(producers.awaitTermination(10, TimeUnit.SECONDS));
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).get(10, TimeUnit.SECONDS);
        }

        long confirmed = futures.stream().map(CompletableFuture::join).filter(RegistrationResult::isConfirmed).count();
        assertEquals(20, confirmed);
        assertEquals(20, session.seatsTaken());
        assertEquals(20, book.countForSession("S1"));
    }

    @Test
    void duplicateSubmissionsFromManyThreadsConfirmOnlyOnce() throws Exception {
        SessionManager sessions = new SessionManager();
        sessions.addSession(new Session("S1", "Open", 50));
        RecordBook book = new RecordBook();
        List<CompletableFuture<RegistrationResult>> futures = new ArrayList<>();
        try (RegistrationProcessor processor = new RegistrationProcessor(new RegistrationService(sessions, book), 4, 32)) {
            for (int i = 0; i < 40; i++) {
                futures.add(processor.submit(person(1), "S1"));
            }
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).get(10, TimeUnit.SECONDS);
        }
        long confirmed = futures.stream().map(CompletableFuture::join).filter(RegistrationResult::isConfirmed).count();
        long duplicates = futures.stream().map(CompletableFuture::join)
                .filter(r -> r.status() == RegistrationStatus.DUPLICATE).count();
        assertEquals(1, confirmed);
        assertEquals(39, duplicates);
    }

    @Test
    void futureCanBeChainedAsynchronously() throws Exception {
        SessionManager sessions = new SessionManager();
        sessions.addSession(new Session("S1", "Chain", 5));
        try (RegistrationProcessor processor = new RegistrationProcessor(
                new RegistrationService(sessions, new RecordBook()), 2, 8)) {
            String receipt = processor.submit(person(1), "S1")
                    .thenApplyAsync(r -> "receipt:" + r.participantId() + ":" + r.status())
                    .get(5, TimeUnit.SECONDS);
            assertEquals("receipt:P1:CONFIRMED", receipt);
        }
    }
}
