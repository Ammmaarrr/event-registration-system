package com.university.event.processing;

import com.university.event.participant.Participant;
import com.university.event.registration.RegistrationResult;
import java.util.concurrent.CompletableFuture;

/** A queued registration request. The consumer completes {@code future} when it has dealt with it. */
record RegistrationRequest(Participant participant, String sessionId, CompletableFuture<RegistrationResult> future) {
}
