/*
 * File: CarSpawner.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Runnable class that represents a task that spawns cars at limited random intervals
 */
package com.cooke.project3.tasks;

import java.awt.Point;

import com.cooke.project3.entities.Car;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityCollection;

/**
 * A car spawner runnable that spawns cars at random controlled intervals
 */
public class CarSpawner implements Runnable {
    private final Direction direction;
    private final int x;
    private final int y;
    private final EntityCollection entities;
    private long spawnRateMillis;
    private static final long defaultRate = 500;

    /**
     * constructs a carspawner that spawn cars at the default velocity at the given
     * direction, the spawn rate lengthens the random interval between spawns
     *
     * @param entities
     * @param d
     * @param x
     * @param y
     * @param spawnRateMillis
     */
    public CarSpawner(EntityCollection entities, Direction d, int x, int y, long spawnRateMillis) {
        this.entities = entities;
        this.direction = d;
        this.x = x;
        this.y = y;
        this.spawnRateMillis = spawnRateMillis;
    }

    public CarSpawner(EntityCollection entities, Direction d, int x, int y, int spawnRateMillis) {
        this.entities = entities;
        this.direction = d;
        this.x = x;
        this.y = y;
        this.spawnRateMillis = (long) spawnRateMillis;
    }

    public CarSpawner(EntityCollection entities, Direction d, int x, int y, double spawnRateMillis) {
        this.entities = entities;
        this.direction = d;
        this.x = x;
        this.y = y;
        if (spawnRateMillis < 1 && spawnRateMillis > 0)
            this.spawnRateMillis = 1;
        if (spawnRateMillis > -1 && spawnRateMillis < 0)
            this.spawnRateMillis = defaultRate;
    }

    public CarSpawner(EntityCollection entities, Direction d, int x, int y) {
        this(entities, d, x, y, defaultRate);
    }

    public CarSpawner(EntityCollection entities, Direction d, Point p) {
        this(entities, d, p.x, p.y, defaultRate);
    }

    public void setSpawnRate(int spawnRate) {
        this.spawnRateMillis = spawnRate;
    }

    public long getSpawnRate() {
        return this.spawnRateMillis;
    }

    /**
     * runnable function, places 2 new cars into the entities controller at random
     * intervals, and at random speeds between 25 and 35 miles per hour
     */
    @Override
    public void run() {
        try {
            for (int i = 0; i < 2; i++) {
                int randomInterval = (int) ((Math.random() * 6) + 2 * spawnRateMillis);
                int randomSpeed = (int) (Math.random() * 11) + 25; // random number between 25 and 35 mph
                Thread.sleep(spawnRateMillis + randomInterval);
                entities.putCar(new Car(this.x, this.y, this.direction, randomSpeed));
                System.out.printf("Car spawned at (%d, %d) moving %s at %d mph\n", this.x, this.y,
                        this.direction.toString(), randomSpeed);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
