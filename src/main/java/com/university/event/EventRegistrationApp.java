package com.university.event;

import com.university.event.participant.Participant;
import com.university.event.processing.RegistrationProcessor;
import com.university.event.records.RecordBook;
import com.university.event.registration.RegistrationResult;
import com.university.event.registration.RegistrationService;
import com.university.event.session.Session;
import com.university.event.session.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/** Demo: 4 producer threads fire 90 requests at 3 sessions while 4 consumer threads process them. */
@SuppressWarnings("PMD.SystemPrintln") // console demo: printing is the whole point
public final class EventRegistrationApp {

    private static final int MAX_TRACE_LINES = 14;

    private EventRegistrationApp() {
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException, TimeoutException {
        SessionManager sessions = new SessionManager();
        sessions.addSession(new Session("S1", "Clean Code", 10));
        sessions.addSession(new Session("S2", "Concurrency", 5));
        sessions.addSession(new Session("S3", "CI/CD", 8));
        RecordBook book = new RecordBook();
        RegistrationService service = new RegistrationService(sessions, book);

        System.out.println("=== Event Registration: concurrent processing demo ===");
        System.out.println("Seats: S1=10, S2=5, S3=8 | producers=4, consumers=4, requests=90 (30 participants x 3 sessions)");
        System.out.println();

        AtomicInteger traced = new AtomicInteger();
        List<CompletableFuture<RegistrationResult>> futures = java.util.Collections.synchronizedList(new ArrayList<>());
        try (RegistrationProcessor processor = new RegistrationProcessor(service, 4, 16)) {
            processor.setWorkerTrace(line -> {
                if (traced.incrementAndGet() <= MAX_TRACE_LINES) {
                    System.out.println("  " + line);
                }
            });
            ExecutorService producers = Executors.newFixedThreadPool(4, r -> new Thread(r, "producer"));
            String[] sessionIds = {"S1", "S2", "S3"};
            for (int p = 1; p <= 30; p++) {
                final Participant participant = new Participant("P" + p, "Participant " + p, "p" + p + "@uni.edu");
                producers.execute(() -> {
                    for (String sid : sessionIds) {
                        futures.add(processor.submit(participant, sid));
                    }
                });
            }
            producers.shutdown();
            producers.awaitTermination(10, TimeUnit.SECONDS);
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).get(10, TimeUnit.SECONDS);
        }

        System.out.println("  ... (remaining trace lines omitted)");
        System.out.println();
        System.out.println("=== Result per session ===");
        for (Session s : sessions.all().stream().sorted(java.util.Comparator.comparing(Session::getId)).toList()) {
            long confirmed = futures.stream().map(CompletableFuture::join)
                    .filter(r -> r.sessionId().equals(s.getId()) && r.isConfirmed()).count();
            long rejected = futures.stream().map(CompletableFuture::join)
                    .filter(r -> r.sessionId().equals(s.getId()) && !r.isConfirmed()).count();
            System.out.printf("%s %-12s capacity=%2d  confirmed=%2d  rejected(full)=%2d  records=%2d  %s%n",
                    s.getId(), s.getTitle(), s.getCapacity(), confirmed, rejected,
                    book.countForSession(s.getId()),
                    confirmed <= s.getCapacity() ? "OK" : "OVERBOOKED");
        }
        System.out.println();
        System.out.println("Total registration records written: " + book.all().size());
    }
}
