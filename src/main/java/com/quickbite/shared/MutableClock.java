package com.quickbite.shared;

import java.time.*;

public class MutableClock extends Clock {
    private Instant now;
    MutableClock(String isoInstant) {
        this.now = Instant.parse(isoInstant);
    }
    void set(String isoInstant) {
        now = Instant.parse(isoInstant);
    }
    void advance(Duration duration) {
        now = now.plus(duration);
    }
    @Override public Instant instant() {
        return now;
    }
    @Override public ZoneId getZone() {
        return ZoneOffset.UTC;
    }
    @Override public Clock withZone(ZoneId zone) {
        throw new UnsupportedOperationException("not needed in tests");
    }
}
