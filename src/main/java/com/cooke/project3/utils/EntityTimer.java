package com.cooke.project3.utils;

public class EntityTimer {
    private double millisAlive = 0;

    public void addMillis(double millis) {
        millisAlive += millis;
    }

    public double getMillis() {
        return millisAlive;
    }

    public double getSeconds() {
        return millisAlive / 1000;
    }

    public int getMinutes() {
        return (int) (getSeconds() / 60);
    }

    public double getRemainderSeconds() {
        return getSeconds() % 60;
    }

    @Override
    public String toString() {
        return String.format("%d:%.4f", getMinutes(), getRemainderSeconds());
    }
}
