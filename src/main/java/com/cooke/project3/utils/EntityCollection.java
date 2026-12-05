package com.cooke.project3.utils;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import com.cooke.project3.entities.Car;
import com.cooke.project3.entities.Entity;
import com.cooke.project3.entities.Stoplight;
import java.util.EnumMap;
import java.util.Map;

public class EntityCollection {
    private ReentrantLock entitiesLock = new ReentrantLock();
    private Condition _needsEmptySpace = entitiesLock.newCondition();

    private ArrayList<Car> cars = new ArrayList<>();
    private ArrayList<Stoplight> stoplights = new ArrayList<>();

    protected final Map<Direction, Integer> carSpawnerCounts = new EnumMap<>(Direction.class);
    int carSpawnCap = 4;

    private int entityCount = 0;
    private int capacity;

    public EntityCollection(int capacity) {
        this.capacity = capacity;
        carSpawnerCounts.put(Direction.NORTH, 0);
        carSpawnerCounts.put(Direction.SOUTH, 0);
        carSpawnerCounts.put(Direction.EAST, 0);
        carSpawnerCounts.put(Direction.WEST, 0);
    }

    public int despawn(SpriteState state) {
        int despawns = 0;
        try {
            entitiesLock.lock();
            for (int i = cars.size() - 1; i >= 0; i--) {
                Entity car = cars.get(i);
                if (car.state.equals(state)) {
                    cars.remove(i);
                    despawns++;
                    this.entityCount--;
                    int num = this.carSpawnerCounts.get(car.getDirection());
                    this.carSpawnerCounts.put(car.getDirection(), num - 1);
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
                cars.clear();
                stoplights.clear();
                entityCount = 0;
                carSpawnerCounts.put(Direction.NORTH, 0);
                carSpawnerCounts.put(Direction.SOUTH, 0);
                carSpawnerCounts.put(Direction.EAST, 0);
                carSpawnerCounts.put(Direction.WEST, 0);

                if (entitiesLock.hasWaiters(_needsEmptySpace))
                    _needsEmptySpace.signal();
            } finally {
                entitiesLock.unlock();
            }
        }
    }

    public void killAllCars() {
        try {
            entitiesLock.lock();
            cars.clear();
            entityCount = stoplights.size();
            carSpawnerCounts.put(Direction.NORTH, 0);
            carSpawnerCounts.put(Direction.SOUTH, 0);
            carSpawnerCounts.put(Direction.EAST, 0);
            carSpawnerCounts.put(Direction.WEST, 0);

            if (entitiesLock.hasWaiters(_needsEmptySpace))
                _needsEmptySpace.signal();
        } finally {
            entitiesLock.unlock();
        }

    }

    public void killAllLights() {
        if (entityCount > 0) {
            try {
                entitiesLock.lock();
                stoplights.clear();
                entityCount = cars.size();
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
            for (int i = cars.size() - 1; i >= 0; i--) {
                Entity car = cars.get(i);
                if (car.state.equals(state)) {
                    cars.remove(i);
                    this.entityCount--;
                    int num = this.carSpawnerCounts.get(car.getDirection());
                    this.carSpawnerCounts.put(car.getDirection(), num - 1);
                }
            }
            if (entitiesLock.hasWaiters(_needsEmptySpace))
                _needsEmptySpace.signal();
        } finally {
            entitiesLock.unlock();
        }
    }

    public void putCar(Car car) {
        try {
            entitiesLock.lock();
            while ((entityCount >= capacity) || (carSpawnerCounts.get(car.getDirection()) >= carSpawnCap))
                _needsEmptySpace.await();
            cars.add(car);
            this.entityCount++;
            int num = carSpawnerCounts.get(car.getDirection());
            this.carSpawnerCounts.put(car.getDirection(), num + 1);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    public void spawnCar(int x, int y, Direction direction, int velocity) {
        try {
            entitiesLock.lock();
            while ((entityCount >= capacity) || (carSpawnerCounts.get(direction) >= carSpawnCap))
                _needsEmptySpace.await();
            Car car = new Car(x, y, direction);
            car.setVelocity(velocity);
            cars.add(car);
            this.entityCount++;
            int num = carSpawnerCounts.get(car.getDirection());
            this.carSpawnerCounts.put(car.getDirection(), num + 1);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    public void spawnStoplight(int x, int y, Direction direction) {
        try {
            entitiesLock.lock();
            Stoplight sl = new Stoplight(x, y, direction);
            stoplights.add(sl);
            this.entityCount++;
        } finally {
            entitiesLock.unlock();
        }
    }

    public void updateEntities() {
        try {
            entitiesLock.lock();
            // collision checker
            for (Stoplight sl : stoplights) {
                for (Car car : cars) {
                    sl.checkCarCollision(car);
                }
            }
            for (Car car : cars) {
                car.update();
            }
            for (Stoplight sl : stoplights) {

                sl.update();
            }
        } finally {
            entitiesLock.unlock();
        }
    }

    public void drawEntities(Graphics2D g2) {
        try {
            entitiesLock.lock();
            for (Entity entity : cars) {
                entity.draw(g2);
            }
            for (Entity entity : stoplights) {
                entity.draw(g2);
            }
        } finally {
            entitiesLock.unlock();
        }
    }

}
