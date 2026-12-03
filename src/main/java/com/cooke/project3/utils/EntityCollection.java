package com.cooke.project3.utils;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import com.cooke.project3.entities.Car;
import com.cooke.project3.entities.Entity;
import com.cooke.project3.entities.Stoplight;

public class EntityCollection {
    private ReentrantLock entitiesLock = new ReentrantLock();
    private Condition _needsEmptySpace = entitiesLock.newCondition();

    private ArrayList<Entity> entities = new ArrayList<>();
    private int entityCount = 0;
    private int capacity;

    public EntityCollection(int capacity) {
        this.capacity = capacity;
    }

    public int despawn(SpriteState state) {
        int despawns = 0;
        try {
            entitiesLock.lock();
            for (int i = 0; i < entities.size(); i++) {
                Entity entity = entities.get(i);
                if (entity.state.equals(state)) {
                    entities.remove(i);
                    despawns++;
                    this.entityCount--;
                }
            }
            if (despawns > 0 && entitiesLock.hasWaiters(_needsEmptySpace))
                _needsEmptySpace.signal();
        } finally {
            entitiesLock.unlock();
        }
        return despawns;
    }

    public void killAll() {
        if (entityCount > 0) {
            try {
                entitiesLock.lock();
                entities.clear();
                if (entitiesLock.hasWaiters(_needsEmptySpace))
                    _needsEmptySpace.signal();
            } finally {
                entitiesLock.unlock();
            }
        }
    }

    public void forceDespawn(SpriteState state) {
        try {
            entitiesLock.lock();
            for (int i = 0; i < entities.size(); i++) {
                Entity entity = entities.get(i);
                if (entity.state.equals(state)) {
                    entities.remove(i);
                    this.entityCount--;
                }
            }
            if (entitiesLock.hasWaiters(_needsEmptySpace))
                _needsEmptySpace.signal();
        } finally {
            entitiesLock.unlock();
        }
    }

    public void spawnCar(int x, int y, Direction direction, int velocity) {
        try {
            entitiesLock.lock();
            Car car = new Car(x, y, direction);
            car.setVelocity(velocity);
            entities.add(car);
            this.entityCount++;
        } finally {
            entitiesLock.unlock();
        }
    }

    public void spawnStoplight(int x, int y, Direction direction) {
        try {
            entitiesLock.lock();
            Stoplight sl = new Stoplight(x, y, direction);
            entities.add(sl);
            this.entityCount++;
        } finally {
            entitiesLock.unlock();
        }
    }

    public void put(Entity ent, SpriteState st) {
        try {
            entitiesLock.lock();
            while (entityCount >= capacity) {
                _needsEmptySpace.await();
            }
            ent.setState(st);
            entities.add(ent);
            this.entityCount++;

        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }

    }

    public void updateEntities() {
        try {
            entitiesLock.lock();

            for (Entity entity : entities) {
                entity.update();
            }
        } finally {
            entitiesLock.unlock();
        }
    }

    public void drawEntities(Graphics2D g2) {
        try {
            entitiesLock.lock();
            for (Entity entity : entities) {
                entity.draw(g2);
            }
        } finally {
            entitiesLock.unlock();
        }
    }

}
