package com.cooke.project3.utils;

public class EntityTimer {
    public static final long NANOS_PER_SECOND = 1_000_000_000;
    public static final long NANOS_PER_MILLI = 1_000_000;
    public static final long MILLIS_PER_SECOND = 1_000;
    private long nanosAlive = 0;

    public void addGameTick(long gameTickNanos) {
        this.nanosAlive += gameTickNanos;
    }

    public long getNanosAlive() {
        return this.nanosAlive;
    }

    public long getMillis() {
        return nanosAlive / NANOS_PER_MILLI;
    }

    public double getSeconds() {
        return getMillis() / (float) MILLIS_PER_SECOND;
    }

    public int getMinutes() {
        return (int) (getSeconds() / 60);
    }

    public double getRemainderSeconds() {
        return getSeconds() % 60;
    }

    @Override
    public String toString() {
        return String.format("%2d:%05.2f", getMinutes(), getRemainderSeconds());
    }
}
