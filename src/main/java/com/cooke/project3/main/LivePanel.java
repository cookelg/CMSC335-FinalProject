package com.cooke.project3.main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import javax.swing.JPanel;

import com.cooke.project3.entities.Car;
import com.cooke.project3.entities.Entity;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityTimer;
import com.cooke.project3.utils.SpriteState;

public class LivePanel extends JPanel implements Runnable {
    // used to control the time in the game loop
    public static final double FPS = 60; // do not change to zero
    public static final double FRAME_TICK = 1 / FPS; // seconds
    public static final double FRAME_TICK_MILLI = 1000 * FRAME_TICK; // milli-seconds
    public static final double FRAME_TICK_NANO = 1000000 * FRAME_TICK_MILLI; // milli-seconds

    // Screen Settings
    final int origialTileSize = 16; // 16 x 16 tile
    final int scale = 3;

    final int tileSize = origialTileSize * scale; // 48 x 48 tile
    final int maxScreenCol = 16;
    final int maxScreenRow = 12;
    public final int screenWidth = tileSize * maxScreenCol; // 768 pixels
    public final int screenHeight = tileSize * maxScreenRow; // 576 pixels

    // TODO: delete this before turn in: KeyHandler
    // KeyHandler keyH = new KeyHandler();
    EntityTimer timer = new EntityTimer();

    // TODO: implement an ArrayList to contain the various entities. below is
    // temporary
    // Car car = new Car(this, keyH);

    public final ArrayList<Entity> entities = new ArrayList<>();
    int entityCap = 5;
    int numberOfEntities = 0;

    // Thead controls
    private ReentrantLock entityListLock = new ReentrantLock();
    private Condition _needsEmptySpace = entityListLock.newCondition();

    Thread livePanelThread;

    public LivePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);

        // TODO: delete this before turn in: KeyHandler
        // this.addKeyListener(keyH);

        this.setFocusable(true);
    }

    // TODO: does not work yet.
    public void put(Entity ent) {
        try {
            entityListLock.lock();
            while (entityCap >= entities.size()) {
                _needsEmptySpace.await();
            }
            entities.add(ent);
            numberOfEntities++;

        } catch (InterruptedException e) {
        } finally {
            entityListLock.unlock();
        }
    }

    public void startThread() {
        livePanelThread = new Thread(this);
        livePanelThread.setName("LivePanel");
        livePanelThread.start();
    }

    @Override
    public void run() {
        // frame rate control uses delta time accumulation
        double deltaTime = FRAME_TICK_NANO;
        double intervalAccumulation = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timeElapsed;
        // TODO: make sure to delete this
        long frameCounter = 0;

        entities.add(new Car(this, 0, 0, Direction.SOUTH));
        entities.add(new Car(this, screenWidth / 2, screenHeight / 2,
                Direction.NORTH));
        entities.add(new Car(this, screenWidth / 2, screenHeight / 2,
                Direction.EAST));
        entities.add(new Car(this, screenWidth / 2, screenHeight / 2,
                Direction.WEST));

        while (livePanelThread != null) {
            currentTime = System.nanoTime();
            timeElapsed = currentTime - lastTime;
            timer.addActualMillis(timeElapsed);
            intervalAccumulation += timeElapsed / deltaTime;
            lastTime = currentTime;

            if (intervalAccumulation >= 1) {
                // When the appropriate amount of time has passed:
                // 1) update the information for all objects,
                // 2) draw all objects to the screen.
                update(timeElapsed);
                repaint();
                // TODO: delete before turn in
                frameCounter++;
                if (frameCounter >= FPS - 5) {
                    System.out.println(timer + "\nActive Threads: " + Thread.activeCount());
                    frameCounter = 0;
                }
                intervalAccumulation--;
            }
        }
    }

    public void update(long timeElapsed) {
        timer.addVirtualMillis(1000 / FPS);
        // update all entities
        for (int i = 0; i < entities.size(); i++) {
            Entity entity = entities.get(i);
            entity.update(timeElapsed);
            if (entity.state == SpriteState.AT_BOUNDARY) {
                entities.remove(i);
                // numberOfEntities--;
                // if (entityListLock.hasWaiters(_needsEmptySpace))
                // _needsEmptySpace.signal();
            }
        }
        // car.update(timeElapsed);
    }

    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // TODO: delete temporary testing code

        // draw all entities
        for (Entity entity : entities) {
            entity.draw(g2);
        }
        // car.draw(g2);

        g2.dispose();
    }
}
