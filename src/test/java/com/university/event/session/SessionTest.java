package com.university.event.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SessionTest {

    @Test
    void reservesSeatWhileSpaceRemains() {
        Session s = new Session("S1", "Clean Code", 2);
        assertEquals(ReservationStatus.RESERVED, s.reserve("P1"));
        assertEquals(1, s.seatsTaken());
    }

    @Test
    void rejectsSecondReservationFromSameParticipant() {
        Session s = new Session("S1", "Clean Code", 2);
        s.reserve("P1");
        assertEquals(ReservationStatus.DUPLICATE, s.reserve("P1"));
        assertEquals(1, s.seatsTaken());
    }

    @Test
    void rejectsReservationOnceCapacityIsReached() {
        Session s = new Session("S1", "Clean Code", 2);
        s.reserve("P1");
        s.reserve("P2");
        assertEquals(ReservationStatus.FULL, s.reserve("P3"));
        assertEquals(2, s.seatsTaken());
    }

    @Test
    void capacityMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Session("S1", "Clean Code", 0));
    }
}
