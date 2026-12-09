/*
 * File: EntityTimer.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Entity Timer Class
 */
package com.cooke.project3.utils;

/**
 * records the time all entities remain alive before despawned, updates at every
 * game tick
 */
public class EntityTimer {
    public static final long NANOS_PER_SECOND = 1_000_000_000;
    public static final long NANOS_PER_MILLI = 1_000_000;
    public static final long MILLIS_PER_SECOND = 1_000;
    private long nanosAlive = 0;

    /**
     * adds a game tick to the totals
     *
     * @param gameTickNanos
     */
    public void addGameTick(long gameTickNanos) {
        this.nanosAlive += gameTickNanos;
    }

    public long getNanosAlive() {
        return this.nanosAlive;
    }

    /**
     * convers nanos to millis
     *
     * @return
     */
    public long getMillis() {
        return nanosAlive / NANOS_PER_MILLI;
    }

    /**
     * converts millis to seconds
     *
     * @return number of seconds alive
     */
    public double getSeconds() {
        return getMillis() / (float) MILLIS_PER_SECOND;
    }

    /**
     * returns an integer for number of minutes alive
     *
     * @return
     */
    public int getMinutes() {
        return (int) (getSeconds() / 60);
    }

    /**
     * Gets the remainder for string formatting
     *
     * @return
     */
    public double getRemainderSeconds() {
        return getSeconds() % 60;
    }

    /**
     * displays the current time on the timer in 00:00 format
     *
     * @return
     */
    @Override
    public String toString() {
        return String.format("%2d:%05.2f", getMinutes(), getRemainderSeconds());
    }
}
