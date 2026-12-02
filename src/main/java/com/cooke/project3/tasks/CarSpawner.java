package com.cooke.project3.tasks;

import com.cooke.project3.entities.Car;
import com.cooke.project3.panels.LivePanel;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityCollection;
import com.cooke.project3.utils.SpriteState;

public class CarSpawner implements Runnable {
    private final Direction direction;
    private final int x;
    private final int y;
    private final EntityCollection entities;
    private final LivePanel lp;
    private long spawnRateMillis;
    private static final long defaultRate = 5000;

    public CarSpawner(EntityCollection entities, LivePanel lp, Direction d, int x, int y, long spawnRateMillis) {
        this.entities = entities;
        this.lp = lp;
        this.direction = d;
        this.x = x;
        this.y = y;
        this.spawnRateMillis = spawnRateMillis;
    }

    public CarSpawner(EntityCollection entities, LivePanel lp, Direction d, int x, int y, int spawnRateMillis) {
        this.entities = entities;
        this.lp = lp;
        this.direction = d;
        this.x = x;
        this.y = y;
        this.spawnRateMillis = (long) spawnRateMillis;
    }

    public CarSpawner(EntityCollection entities, LivePanel lp, Direction d, int x, int y, double spawnRateMillis) {
        this.entities = entities;
        this.lp = lp;
        this.direction = d;
        this.x = x;
        this.y = y;
        if (spawnRateMillis < 1 && spawnRateMillis > 0)
            this.spawnRateMillis = 1;
        if (spawnRateMillis > -1 && spawnRateMillis < 0)
            this.spawnRateMillis = defaultRate;
    }

    public CarSpawner(EntityCollection entities, LivePanel lp, Direction d, int x, int y) {
        this(entities, lp, d, x, y, defaultRate);
    }

    public void setSpawnRate(int spawnRate) {
        this.spawnRateMillis = spawnRate;
    }

    public long getSpawnRate() {
        return this.spawnRateMillis;
    }

    @Override
    public void run() {
        entities.put(new Car(this.lp, this.x, this.y, this.direction), SpriteState.MOVING);
        System.out.printf("Car spawned at (%d, %d) moving %s\n", this.x, this.y, this.direction.toString());
    }

}
