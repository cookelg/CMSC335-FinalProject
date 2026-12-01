package com.cooke.project3.entities;

import com.cooke.project3.main.LivePanel;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityTimer;

public class CarSpawner implements Runnable {
    private final LivePanel lp;
    public final Direction direction;
    public final EntityTimer timer = new EntityTimer();
    public final int x;
    public final int y;

    public CarSpawner(LivePanel lp, Direction d, int x, int y) {
        this.lp = lp;
        this.direction = d;
        this.x = x;
        this.y = y;
    }

    // TODO: still doesn't work
    @Override
    public void run() {
        try {
            for (int i = 0; i < 10; i++) {
                Thread.sleep((int) (Math.random() * 100));
                System.out.println("Adding item " + i);
                lp.put(new Car(this.lp, this.x, this.y, this.direction));
            }
        } catch (InterruptedException ie) {
        }

        System.out.println("Producer Finished");
    }

}
