package com.cooke.project3.tasks;

import com.cooke.project3.utils.EntityCollection;
import com.cooke.project3.utils.SpriteState;

public class EntityDespawner implements Runnable {
    private EntityCollection entities;
    private int respawnRate = 15; // the number of ticks between respawn checks
    public Thread despawnerThread;

    public EntityDespawner(EntityCollection entities) {
        this.entities = entities;
    }

    @Override
    public void run() {
        int boundaryDespawns = entities.despawn(SpriteState.AT_BOUNDARY);
        int userDespawns = entities.despawn(SpriteState.USER_DESPAWN);

        if (boundaryDespawns > 0)
            System.out.println("Despawned " + boundaryDespawns + " entities at boundary");
        if (userDespawns > 0)
            System.out.println("Despawned " + boundaryDespawns + " entities selected by user");
        boundaryDespawns = 0;
        userDespawns = 0;
    }

    public int getRespawnRate() {
        return this.respawnRate;
    }

    public void setRespawnRate(int respawnRate) {
        this.respawnRate = respawnRate;
    }

}
