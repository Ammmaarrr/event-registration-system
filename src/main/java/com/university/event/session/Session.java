package com.university.event.session;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A conference session with a fixed number of seats.
 * The duplicate check and the capacity check happen under one lock,
 * so two threads can never both take the last seat.
 */
public class Session {

    private final String id;
    private final String title;
    private final int capacity;
    private final Set<String> attendees = new HashSet<>();
    private final ReentrantLock lock = new ReentrantLock();

    public Session(String id, String title, int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive: " + capacity);
        }
        this.id = id;
        this.title = title;
        this.capacity = capacity;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getCapacity() {
        return capacity;
    }

    public ReservationStatus reserve(String participantId) {
        lock.lock();
        try {
            if (attendees.contains(participantId)) {
                return ReservationStatus.DUPLICATE;
            }
            if (isFull()) {
                return ReservationStatus.FULL;
            }
            attendees.add(participantId);
            return ReservationStatus.RESERVED;
        } finally {
            lock.unlock();
        }
    }

    private boolean isFull() {
        return attendees.size() >= capacity;
    }

    public int seatsTaken() {
        lock.lock();
        try {
            return attendees.size();
        } finally {
            lock.unlock();
        }
    }
}
