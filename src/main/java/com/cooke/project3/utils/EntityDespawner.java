package com.cooke.project3.utils;

import com.cooke.project3.main.LivePanel;

public class EntityDespawner implements Runnable {
    private EntityCollection entities;
    private volatile boolean running = true;
    private int respawnRate = 15; // the number of ticks between respawn checks
    public Thread despawnerThread;

    public EntityDespawner(EntityCollection entities) {
        this.entities = entities;
    }

    public void startThread() {
        this.despawnerThread = new Thread(this);
        this.despawnerThread.setName("DespawnerThread");
        this.despawnerThread.start();
    }

    public void stop() {
        this.running = false;
    }

    @Override
    public void run() {
        try {
            while (running) {
                Thread.sleep((long) (respawnRate * LivePanel.FRAME_TICK_MILLI));
                int boundaryDespawns = entities.despawn(SpriteState.AT_BOUNDARY);
                int userDespawns = entities.despawn(SpriteState.USER_DESPAWN);

                if (boundaryDespawns > 0)
                    System.out.println("Despawned " + boundaryDespawns + " entities at boundary");
                if (userDespawns > 0)
                    System.out.println("Despawned " + boundaryDespawns + " entities selected by user");
                boundaryDespawns = 0;
                userDespawns = 0;
            }

        } catch (InterruptedException e) {
            stop();
            System.out.println("Despawner stopped");
            e.printStackTrace();
        }
    }

    public int getRespawnRate() {
        return this.respawnRate;
    }

    public void setRespawnRate(int respawnRate) {
        this.respawnRate = respawnRate;
    }

}
