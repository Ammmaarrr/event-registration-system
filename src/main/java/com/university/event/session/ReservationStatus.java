package com.university.event.session;

/** Outcome of trying to reserve a seat in a session. */
public enum ReservationStatus {
    RESERVED,
    DUPLICATE,
    FULL
}
