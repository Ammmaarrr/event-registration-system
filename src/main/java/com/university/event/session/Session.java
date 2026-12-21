package com.university.event.session;

/** RED stub: always accepts. The tests below must fail against it. */
public class Session {

    private final String id;
    private final String title;
    private final int capacity;

    public Session(String id, String title, int capacity) {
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
        return ReservationStatus.RESERVED;
    }

    public int seatsTaken() {
        return 0;
    }
}
