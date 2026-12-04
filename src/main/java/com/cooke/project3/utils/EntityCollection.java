package com.cooke.project3.utils;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import com.cooke.project3.entities.Car;
import com.cooke.project3.entities.Entity;
import com.cooke.project3.entities.Stoplight;

public class EntityCollection {
    private ReentrantLock entitiesLock = new ReentrantLock();
    private Condition _needsEmptySpace = entitiesLock.newCondition();

    private ArrayList<Car> cars = new ArrayList<>();
    private ArrayList<Stoplight> stoplights = new ArrayList<>();
    private int entityCount = 0;
    private int capacity;

    public EntityCollection(int capacity) {
        this.capacity = capacity;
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
            while (entityCount >= capacity)
                _needsEmptySpace.await();
            cars.add(car);
            this.entityCount++;
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    public void spawnCar(int x, int y, Direction direction, int velocity) {
        try {
            entitiesLock.lock();
            while (entityCount >= capacity)
                _needsEmptySpace.await();
            Car car = new Car(x, y, direction);
            car.setVelocity(velocity);
            cars.add(car);
            this.entityCount++;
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
            // condition 1: all cars at a red light will stop
            // - any car set to moving
            // TODO: LEFT OFF HERE
            for (Car car : cars) {
                for (Stoplight light : stoplights) {
                    Rectangle sensor = car.boundingBoxes[0];
                    if (light.checkCollision(sensor)) {
                        switch (light.getState()) {
                            case ALL_RED:
                                car.setState(SpriteState.STOPPED_FOR_LIGHT);
                                break;
                            case V_TRAFFIC_GREEN:
                                switch (car.getDirection()) {
                                    case NORTH:
                                    case SOUTH:
                                        car.setState(SpriteState.MOVING);
                                        break;
                                    case EAST:
                                    case WEST:
                                        car.setState(SpriteState.STOPPED_FOR_LIGHT);
                                        break;
                                }
                                break;
                            case V_TRAFFIC_YELLOW:
                                switch (car.getDirection()) {
                                    case NORTH:
                                    case SOUTH:
                                        car.setState(SpriteState.MOVING);
                                        break;
                                    case EAST:
                                    case WEST:
                                        car.setState(SpriteState.STOPPED_FOR_LIGHT);
                                        break;
                                }
                                break;
                            case H_TRAFFIC_GREEN:
                                switch (car.getDirection()) {
                                    case NORTH:
                                    case SOUTH:
                                        car.setState(SpriteState.STOPPED_FOR_LIGHT);
                                        break;
                                    case EAST:
                                    case WEST:
                                        car.setState(SpriteState.MOVING);
                                        break;
                                }
                                break;
                            case H_TRAFFIC_YELLOW:
                                switch (car.getDirection()) {
                                    case NORTH:
                                    case SOUTH:
                                        car.setState(SpriteState.STOPPED_FOR_LIGHT);
                                        break;
                                    case EAST:
                                    case WEST:
                                        car.setState(SpriteState.MOVING);
                                        break;
                                }
                                break;
                            default:
                                if (car.getState() == SpriteState.MOVING)
                                    break;
                        }
                    }
                }
            }
            for (int i = 0; i < cars.size(); i++) {
                Rectangle iSensor = cars.get(i).boundingBoxes[0];
                Rectangle iBody = cars.get(i).boundingBoxes[1];
                for (int j = i + 1; j < cars.size(); j++) {
                    Rectangle jSensor = cars.get(j).boundingBoxes[0];
                    Rectangle jBody = cars.get(j).boundingBoxes[1];
                    if (iSensor.intersects(jBody)) {
                        cars.get(i).setState(SpriteState.STOPPED_FOR_CAR);
                        break;
                    }
                    if (jSensor.intersects(iBody)) {
                        cars.get(j).setState(SpriteState.STOPPED_FOR_CAR);
                    }

                }
            }
            for (Entity sl : stoplights) {
                sl.update();
            }
            for (Car car : cars) {
                car.update();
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
