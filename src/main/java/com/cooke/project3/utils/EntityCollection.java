/*
 * File: EntityCollection.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: EntityCllection class used to control access to the entities
 */
package com.cooke.project3.utils;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import com.cooke.project3.entities.Car;
import com.cooke.project3.entities.Entity;
import com.cooke.project3.entities.Stoplight;
import com.cooke.project3.main.Settings;

import java.util.EnumMap;
import java.util.Map;

/**
 * Entity collection class used to contol thread access to the data structures
 * containing the entities on screen
 */
public class EntityCollection {

    private ReentrantLock entitiesLock = new ReentrantLock();
    private Condition _needsEmptySpace = entitiesLock.newCondition();
    private Condition _needsUnPaused = entitiesLock.newCondition();

    private boolean paused = false;

    private ArrayList<Car> cars = new ArrayList<>();
    private ArrayList<Stoplight> stoplights = new ArrayList<>();

    protected final Map<Direction, Integer> carSpawnerCounts = new EnumMap<>(Direction.class);
    protected final Map<Direction, Integer> carSpawnerCaps = new EnumMap<>(Direction.class);
    int carSpawnCapV = 10;
    int carSpawnCapH = 30;

    int userCarSpawns = 0;
    int userSpawnCap = 10;

    private int entityCount = 0;
    private int capacity;

    private boolean displayCarData = false;

    /**
     * instantiates a new enntity collection with a given capacity to prevent too
     * many entities from spawning
     *
     * @param capacity
     */
    public EntityCollection(int capacity) {
        this.capacity = capacity;
        carSpawnerCounts.put(Direction.NORTH, 0);
        carSpawnerCounts.put(Direction.SOUTH, 0);
        carSpawnerCounts.put(Direction.EAST, 0);
        carSpawnerCounts.put(Direction.WEST, 0);
        carSpawnerCaps.put(Direction.NORTH, carSpawnCapV);
        carSpawnerCaps.put(Direction.SOUTH, carSpawnCapV);
        carSpawnerCaps.put(Direction.EAST, carSpawnCapH);
        carSpawnerCaps.put(Direction.WEST, carSpawnCapH);
    }

    /**
     * starts/stops the game loop, holds the lock until the play buton is pressed
     */
    public void togglePause() {
        try {
            entitiesLock.lock();
            if (this.paused) {
                this.paused = false;
                System.out.println("System Un-Paused");
                if (entitiesLock.hasWaiters(_needsUnPaused))
                    _needsUnPaused.signal();
            } else {
                System.out.println("System Paused");
                this.paused = true;
            }
        } finally {
            entitiesLock.unlock();
        }

    }

    /**
     * despawn all entities that match the given state
     *
     * @param state
     * @return
     */
    public int despawn(SpriteState state) {
        int despawns = 0;
        try {
            entitiesLock.lock();
            while (paused)
                _needsUnPaused.await();
            for (int i = cars.size() - 1; i >= 0; i--) {
                Entity car = cars.get(i);
                if (car.state.equals(state)) {
                    cars.remove(i);
                    despawns++;
                    this.entityCount--;
                    if (car.userSpawned) {
                        userCarSpawns--;
                    } else {
                        int num = this.carSpawnerCounts.get(car.getDirection());
                        this.carSpawnerCounts.put(car.getDirection(), num - 1);
                    }
                }
            }
            if (entitiesLock.hasWaiters(_needsUnPaused))
                _needsUnPaused.signal();
            if (despawns > 0 && entitiesLock.hasWaiters(_needsEmptySpace))
                _needsEmptySpace.signal();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
        return despawns;
    }

    /**
     * kills all entities on screen
     */
    public void killAll() {
        if (entityCount > 0) {
            try {
                entitiesLock.lock();
                while (paused)
                    _needsUnPaused.await();
                cars.clear();
                stoplights.clear();
                entityCount = 0;
                userCarSpawns = 0;
                carSpawnerCounts.put(Direction.NORTH, 0);
                carSpawnerCounts.put(Direction.SOUTH, 0);
                carSpawnerCounts.put(Direction.EAST, 0);
                carSpawnerCounts.put(Direction.WEST, 0);

                if (entitiesLock.hasWaiters(_needsUnPaused))
                    _needsUnPaused.signal();

                if (entitiesLock.hasWaiters(_needsEmptySpace))
                    _needsEmptySpace.signal();
            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                entitiesLock.unlock();
            }
        }
    }

    /**
     * kills all cars on screen
     */
    public void killAllCars() {
        try {
            entitiesLock.lock();
            while (paused)
                _needsUnPaused.await();
            cars.clear();
            entityCount = stoplights.size();
            userCarSpawns = 0;
            carSpawnerCounts.put(Direction.NORTH, 0);
            carSpawnerCounts.put(Direction.SOUTH, 0);
            carSpawnerCounts.put(Direction.EAST, 0);
            carSpawnerCounts.put(Direction.WEST, 0);

            if (entitiesLock.hasWaiters(_needsUnPaused))
                _needsUnPaused.signal();

            if (entitiesLock.hasWaiters(_needsEmptySpace))
                _needsEmptySpace.signal();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }

    }

    /**
     * kills all stoplights on screen
     */
    public void killAllLights() {
        if (entityCount > 0) {
            try {
                entitiesLock.lock();
                while (paused)
                    _needsUnPaused.await();
                stoplights.clear();
                entityCount = cars.size();
                if (entitiesLock.hasWaiters(_needsUnPaused))
                    _needsUnPaused.signal();
                if (entitiesLock.hasWaiters(_needsEmptySpace))
                    _needsEmptySpace.signal();
            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                entitiesLock.unlock();
            }
        }
    }

    /**
     * despawns cars with a given state
     *
     * @param state
     */
    public void forceDespawn(SpriteState state) {
        try {
            entitiesLock.lock();
            while (paused)
                _needsUnPaused.await();
            for (int i = cars.size() - 1; i >= 0; i--) {
                Entity car = cars.get(i);
                if (car.state.equals(state)) {
                    cars.remove(i);
                    this.entityCount--;
                    if (car.userSpawned) {
                        userCarSpawns--;
                    } else {
                        int num = this.carSpawnerCounts.get(car.getDirection());
                        this.carSpawnerCounts.put(car.getDirection(), num - 1);
                    }
                }
            }
            if (entitiesLock.hasWaiters(_needsUnPaused))
                _needsUnPaused.signal();
            if (entitiesLock.hasWaiters(_needsEmptySpace))
                _needsEmptySpace.signal();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    /**
     * puts a car into the Cars Enum Map if there is room
     *
     * @param car
     */
    public void putCar(Car car) {
        try {
            entitiesLock.lock();
            while (paused)
                _needsUnPaused.await();
            int carCount = carSpawnerCounts.get(car.getDirection());
            int carCap = carSpawnerCaps.get(car.getDirection());
            while ((entityCount >= capacity) || (carCount >= carCap)) {
                String prefix = "Car Spawn " + car.getDirection() + " stopped.";
                String report;
                if (entityCount >= capacity)
                    report = prefix + " Entity capacity reached.";
                else
                    report = prefix + " Capacity for " + car.getDirection().toString()
                            + "BOUND cars reached. Waiting for despawn";
                System.out.println(report);
                _needsEmptySpace.await();
            }
            cars.add(car);
            this.entityCount++;
            this.carSpawnerCounts.put(car.getDirection(), carCount + 1);
            System.out.println(this.getSpawnCounts());
            if (entitiesLock.hasWaiters(_needsUnPaused))
                _needsUnPaused.signal();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    /**
     * User will use this method to spawn a car with the cursor from Status Panel
     *
     * @param x
     * @param y
     * @param direction
     * @param velocity
     */
    public void spawnCar(int x, int y, Direction direction, int velocity) {
        try {
            entitiesLock.lock();
            while (paused)
                _needsUnPaused.await();
            boolean entitiesCapped = entityCount >= capacity;
            boolean userSpawnsCapped = userCarSpawns >= userSpawnCap;
            if (!entitiesCapped && !userSpawnsCapped) {
                Car car = new Car(x, y, direction);
                car.userSpawned = true;
                cars.add(car);
                this.entityCount++;
                this.userCarSpawns++;
                System.out.println(this.getUserSpawnedCounts());
            } else if (userSpawnsCapped) {
                String report = "Car Spawn " + direction + " stopped. Capacity for user spawned cars reached.";
                System.out.println(report);
            } else {
                String report = "Car Spawn " + direction + " stopped. Entity capacity reached";
                System.out.println(report);

            }
            if (entitiesLock.hasWaiters(_needsUnPaused))
                _needsUnPaused.signal();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    /**
     * Puts a stoplight into the stoplight enum map
     *
     * @param x
     * @param y
     * @param direction
     */
    public void spawnStoplight(int x, int y, Direction direction) {
        try {
            entitiesLock.lock();
            while (paused)
                _needsUnPaused.await();
            while (entityCount >= capacity) {
                String report = "Stoplight Spawn stopped. Entity capacity reached.";
                System.out.println(report);
                _needsEmptySpace.await();
            }
            Stoplight sl = new Stoplight(x, y, direction);
            stoplights.add(sl);
            this.entityCount++;

            System.out.print(this.getEntityCount());
            if (entitiesLock.hasWaiters(_needsUnPaused))
                _needsUnPaused.signal();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    /**
     * updates all entity positions
     */
    public void updateEntities() {
        try {
            entitiesLock.lock();
            while (paused)
                _needsUnPaused.await();
            // collision checker
            collisionUpdate();

            for (Car car : cars) {
                car.update();
            }
            for (Stoplight sl : stoplights) {

                sl.update();
            }
            if (entitiesLock.hasWaiters(_needsUnPaused))
                _needsUnPaused.signal();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    /**
     * detects all collisions from cars and stoplights
     */
    public void collisionUpdate() {
        // 1) stop cars running into things
        for (Car car : cars) {
            car.beingChecked = true;
            for (Car otherCar : cars) {
                // a car should skip itself in the check
                if (otherCar.beingChecked)
                    continue;
                // if someones in front of me, i stop
                if (car.checkFrontCollisionWithCar(otherCar)) {
                    car.setState(SpriteState.STOPPED_FOR_CAR);
                }
            }
            car.beingChecked = false;
        }
        // 2) All cars with sensors not colliding other cars can go.
        for (Car car : cars) {
            car.beingChecked = true;
            boolean hitACar = false;
            for (Car otherCar : cars) {
                // a car should skip itself in the check
                if (otherCar.beingChecked)
                    continue;
                // if someone else crashes into me, stop them
                if (car.checkFrontCollisionWithCar(otherCar)) {
                    hitACar = true;
                }
            } // when exited, all other cars in list were evaluated for current car
              // if this car didn't hit another car, set him to move
            if (!hitACar)
                car.setState(SpriteState.MOVING);
            car.beingChecked = false;
        } // end front collision check

        // 3) stop cars at red lights, cars at green will start moving again
        for (Stoplight sl : stoplights) {
            for (Car car : cars) {
                sl.checkCarCollision(car);
            }
        }
    }

    /**
     * draws all entities to the live panel
     *
     * @param g2
     */
    public void drawEntities(Graphics2D g2) {
        try {
            entitiesLock.lock();
            while (paused)
                _needsUnPaused.await();
            for (Entity entity : cars) {
                entity.draw(g2);
            }
            for (Entity entity : stoplights) {
                entity.draw(g2);
            }
            if (entitiesLock.hasWaiters(_needsUnPaused))
                _needsUnPaused.signal();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    /**
     * draws the car location, live speed, state, and distance travelled in the top
     * left of live panel
     *
     * @param g2
     */
    public void drawCarInformation(Graphics2D g2) {
        if (displayCarData) {
            try {
                entitiesLock.lock();
                while (paused)
                    _needsUnPaused.await();
                for (int i = 0; i < cars.size(); i++) {
                    String carInfo = cars.get(i).toString();
                    g2.setColor(Color.WHITE);
                    g2.drawString(carInfo, Settings.tileSize, Settings.tileSize + Settings.tileSize * i);
                }
                if (entitiesLock.hasWaiters(_needsUnPaused))
                    _needsUnPaused.signal();
            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                entitiesLock.unlock();
            }
        }
    }

    public void toggleCarInformation() {
        try {
            entitiesLock.lock();
            if (displayCarData)
                this.displayCarData = false;
            else
                this.displayCarData = true;
        } finally {
            entitiesLock.unlock();
        }
    }

    public String getSpawnCounts() {
        int countN = carSpawnerCounts.get(Direction.NORTH);
        int countS = carSpawnerCounts.get(Direction.SOUTH);
        int countE = carSpawnerCounts.get(Direction.EAST);
        int countW = carSpawnerCounts.get(Direction.WEST);
        return String.format("Northbound: %d / Southbound: %d / Eastbound: %d / Westbound: %d",
                countN, countS, countE, countW);
    }

    public String getUserSpawnedCounts() {
        int count = userCarSpawns;
        return "User Spawned Cars: " + count;
    }

    public String getEntityCount() {
        int count = this.entityCount;
        return "Entities on screen: " + count;
    }
}
