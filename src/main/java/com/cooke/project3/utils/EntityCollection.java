package com.cooke.project3.utils;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import com.cooke.project3.entities.Entity;

public class EntityCollection {
    private ReentrantLock entitiesLock = new ReentrantLock();
    private Condition _needsEntity = entitiesLock.newCondition();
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
            while (entityCount == 0) {
                _needsEntity.await();
            }
            for (int i = 0; i < entities.size(); i++) {
                Entity entity = entities.get(i);
                if (entity.state.equals(state)) {
                    entities.remove(i);
                    despawns++;
                }
            }
            if (entitiesLock.hasWaiters(_needsEmptySpace))
                _needsEmptySpace.signal();

        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
        return despawns;
    }

    public void put(Entity ent, SpriteState st) {
        try {
            entitiesLock.lock();
            while (entityCount >= capacity) {
                _needsEmptySpace.await();
            }
            ent.setState(st);
            entities.add(ent);
            this.capacity++;

            if (entitiesLock.hasWaiters(_needsEntity)) {
                _needsEntity.signal();
            }

        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }

    }

    public void updateEntities(long timeElapsed) {
        try {
            entitiesLock.lock();
            while (entityCount == 0) {
                _needsEntity.await();
            }
            for (Entity entity : entities) {
                entity.update(timeElapsed);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

    public void drawEntities(Graphics2D g2) {
        try {
            entitiesLock.lock();
            while (entityCount == 0) {
                _needsEntity.await();
            }
            for (Entity entity : entities) {
                entity.draw(g2);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            entitiesLock.unlock();
        }
    }

}
