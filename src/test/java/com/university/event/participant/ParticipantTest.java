package com.university.event.participant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ParticipantTest {

    @Test
    void validParticipantIsCreated() {
        Participant p = new Participant("P1", "Ayesha", "ayesha@uni.edu");
        assertEquals("P1", p.id());
    }

    @Test
    void blankIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Participant(" ", "Ayesha", "a@uni.edu"));
    }

    @Test
    void invalidEmailIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Participant("P1", "Ayesha", "not-an-email"));
    }
}
