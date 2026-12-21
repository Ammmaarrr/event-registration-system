package com.university.event.processing;

import com.university.event.participant.Participant;
import com.university.event.registration.RegistrationResult;
import com.university.event.registration.RegistrationService;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Producer-consumer front end for registrations.
 * Producers call {@link #submit}; a fixed pool of consumer threads takes requests off a bounded queue
 * and runs them through {@link RegistrationService}. Callers get a CompletableFuture back.
 */
public class RegistrationProcessor implements AutoCloseable {

    private static final RegistrationRequest POISON = new RegistrationRequest(null, null, null);

    private final BlockingQueue<RegistrationRequest> queue;
    private final ExecutorService consumers;
    private final RegistrationService service;
    private final int consumerCount;
    private final AtomicInteger processed = new AtomicInteger();
    private final AtomicReference<Consumer<String>> workerTrace = new AtomicReference<>(line -> { });

    public RegistrationProcessor(RegistrationService service, int consumerCount, int queueCapacity) {
        this.service = service;
        this.consumerCount = consumerCount;
        this.queue = new LinkedBlockingQueue<>(queueCapacity);
        this.consumers = Executors.newFixedThreadPool(consumerCount, namedThreads());
        for (int i = 0; i < consumerCount; i++) {
            consumers.execute(this::consumeLoop);
        }
    }

    /** Optional hook used by the demo to show which worker handled which request. */
    public void setWorkerTrace(Consumer<String> trace) {
        this.workerTrace.set(trace);
    }

    /** Producer side. Blocks if the queue is full, which gives natural back-pressure. */
    public CompletableFuture<RegistrationResult> submit(Participant participant, String sessionId) {
        CompletableFuture<RegistrationResult> future = new CompletableFuture<>();
        try {
            queue.put(new RegistrationRequest(participant, sessionId, future));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            future.completeExceptionally(e);
        }
        return future;
    }

    public int processedCount() {
        return processed.get();
    }

    private void consumeLoop() {
        try {
            while (true) {
                RegistrationRequest request = queue.take();
                if (request == POISON) {
                    return;
                }
                handle(request);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @SuppressWarnings("PMD.AvoidCatchingGenericException") // a worker must survive a bad request; the failure goes to the caller's future
    private void handle(RegistrationRequest request) {
        try {
            RegistrationResult result = service.register(request.participant(), request.sessionId());
            processed.incrementAndGet();
            workerTrace.get().accept(String.format("%-14s %-5s -> %-4s : %s",
                    Thread.currentThread().getName(), request.participant().id(), request.sessionId(), result.status()));
            request.future().complete(result);
        } catch (RuntimeException e) {
            request.future().completeExceptionally(e);
        }
    }

    /** Lets queued work finish, then stops the consumers. */
    @Override
    public void close() {
        try {
            for (int i = 0; i < consumerCount; i++) {
                queue.put(POISON);
            }
            consumers.shutdown();
            if (!consumers.awaitTermination(10, TimeUnit.SECONDS)) {
                consumers.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            consumers.shutdownNow();
        }
    }

    private static java.util.concurrent.ThreadFactory namedThreads() {
        AtomicInteger n = new AtomicInteger(1);
        return r -> new Thread(r, "consumer-" + n.getAndIncrement());
    }
}
