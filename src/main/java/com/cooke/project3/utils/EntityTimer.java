package com.cooke.project3.utils;

public class EntityTimer {
    private double millisAliveVirtual = 0;

    public void addVirtualMillis(double virtualMillis) {
        millisAliveVirtual += virtualMillis;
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

    @Override
    public String toString() {
        return String.format("time on screen: %2d:%.4f",
                getVirtualMinutes(), getRemainderVirtualSeconds());
    }
}
