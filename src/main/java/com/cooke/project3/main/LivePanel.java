package com.cooke.project3.main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import com.cooke.project3.utils.EntityCollection;
import com.cooke.project3.utils.EntityTimer;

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

    public final EntityCollection entities;

    // Thead controls
    private volatile boolean running = true;

    Thread livePanelThread;

    public LivePanel(EntityCollection entities) {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);

        this.setFocusable(true);
        this.entities = entities;
    }

    public void startThread() {
        livePanelThread = new Thread(this);
        livePanelThread.setName("LivePanel");
        livePanelThread.start();
    }

    public void stop() {
        this.running = false;
    }

    @Override
    public void run() {
        // frame rate control uses delta time accumulation
        double deltaTime = FRAME_TICK_NANO;
        double intervalAccumulation = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timeElapsed;
        currentTime = System.nanoTime();
        timeElapsed = currentTime - lastTime;
        intervalAccumulation += timeElapsed / deltaTime;
        lastTime = currentTime;

        if (intervalAccumulation >= 1) {
            // When the appropriate amount of time has passed:
            // 1) update the information for all objects,
            // 2) draw all objects to the screen.
            entities.updateEntities(timeElapsed);
            repaint();

            intervalAccumulation--;
        }
    }

    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // TODO: delete temporary testing code

        // draw all entities
        entities.drawEntities(g2);
        // car.draw(g2);

        g2.dispose();
    }
}
