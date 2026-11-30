package com.cooke.project3.utils;

public class EntityTimer {
    private double millisAliveVirtual = 0;
    private double millisAliveActual = 0;

    public void addVirtualMillis(double virtualMillis) {
        millisAliveVirtual += virtualMillis;
    }

    public void addActualMillis(long actualNanos) {
        millisAliveActual += actualNanos / 1000000.0;
        ;
    }

    public double getVirtualMillis() {
        return millisAliveVirtual;
    }

    public double getVirtualSeconds() {
        return millisAliveVirtual / 1000;
    }

    public int getVirtualMinutes() {
        return (int) (getVirtualSeconds() / 60);
    }

    public double getRemainderVirtualSeconds() {
        return getVirtualSeconds() % 60;
    }

    public double getActualMillis() {
        return millisAliveActual;
    }

    public double getActualSeconds() {
        return millisAliveActual / 1000;
    }

    public int getActualMinutes() {
        return (int) (getActualSeconds() / 60);
    }

    public double getRemainderActualSeconds() {
        return getActualSeconds() % 60;
    }

    @Override
    public String toString() {
        return String.format("virtual time: %2d:%.4f / actual time: %2d:%.4f",
                getVirtualMinutes(), getRemainderVirtualSeconds(), getActualMinutes(), getRemainderActualSeconds());
    }
}
