package com.cooke.project3.entities;

import com.cooke.project3.main.LivePanel;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityCollection;
import com.cooke.project3.utils.EntityTimer;
import com.cooke.project3.utils.SpriteState;

public class CarSpawner implements Runnable {
    public final Direction direction;
    public final EntityTimer timer = new EntityTimer();
    public final int x;
    public final int y;
    public final EntityCollection entities;
    public final LivePanel lp;
    public int spawnRate = 15;
    public Thread carSpawnerThread;

    public CarSpawner(EntityCollection entities, LivePanel lp, Direction d, int x, int y) {
        this.entities = entities;
        this.lp = lp;
        this.direction = d;
        this.x = x;
        this.y = y;
    }

    public void startThread() {
        this.carSpawnerThread = new Thread(this);
        this.carSpawnerThread.setName("Car spawner Thread");
        this.carSpawnerThread.start();
    }

    // TODO: still doesn't work
    @Override
    public void run() {
        try {
            for (int i = 0; i < 10; i++) {
                Thread.sleep((int) (spawnRate * LivePanel.FRAME_TICK_MILLI));
                System.out.println("Adding item " + i);
                entities.put(new Car(this.lp, this.x, this.y, this.direction), SpriteState.MOVING);
            }
        } catch (InterruptedException ie) {
        }

        System.out.println("Producer Finished");
    }

}
