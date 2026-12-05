package com.cooke.project3.panels;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import com.cooke.project3.main.Settings;
import com.cooke.project3.tiles.TileManager;
import com.cooke.project3.utils.EntityCollection;

public class LivePanel extends JPanel implements Runnable {
    // used to control the time in the game loop
    public static final double FPS = 60; // do not change to zero
    public static final double FRAME_TICK = 1 / FPS; // seconds
    public static final double FRAME_TICK_MILLI = 1000 * FRAME_TICK; // milli-seconds
    public static final double FRAME_TICK_NANO = 1000000 * FRAME_TICK_MILLI; // milli-seconds

    // Screen Settings
    // final int origialTileSize = 16; // 16 x 16 tile
    // final int scale = 3;
    //
    // final int tileSize = origialTileSize * scale; // 48 x 48 tile
    // final int maxScreenCol = 16;
    // final int maxScreenRow = 12;
    // public final int screenWidth = tileSize * maxScreenCol; // 768 pixels
    // public final int screenHeight = tileSize * maxScreenRow; // 576 pixels

    public final EntityCollection entities;
    public final TileManager tileM;

    // Game loop stuff
    double deltaTime = Settings.FRAME_TICK_NANO;
    double intervalAccumulation = 0;
    long lastTime;
    long currentTime;
    long timeElapsed;

    public LivePanel(EntityCollection entities, TileManager tileM) {
        this.setPreferredSize(new Dimension(Settings.screenWidth, Settings.screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.setFocusable(true);
        this.entities = entities;
        this.tileM = tileM;
    }

    @Override
    public void run() {
        resetTime();
        while (!Thread.currentThread().isInterrupted()) {
            currentTime = System.nanoTime();
            timeElapsed = currentTime - lastTime;
            intervalAccumulation += timeElapsed / deltaTime;
            lastTime = currentTime;

            if (intervalAccumulation >= 1) {
                entities.updateEntities();
                repaint();
                intervalAccumulation--;
            }
        }
    }

    public void resetTime() {
        lastTime = System.nanoTime();
        intervalAccumulation = 0;
    }

    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // TODO: delete temporary testing code

        tileM.draw(g2);
        // draw all entities
        entities.drawEntities(g2);
        // car.draw(g2);

        g2.dispose();
    }
}
