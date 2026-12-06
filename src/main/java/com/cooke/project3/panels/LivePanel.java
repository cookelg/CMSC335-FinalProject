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

    public final EntityCollection entities;
    public final TileManager tileM;

    // int drawTextCounter = 0; // update every 15 frames
    // private final int FRAMES_BEFORE_TEXT = 15;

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

        tileM.draw(g2);
        // draw all entities
        entities.drawEntities(g2);

        entities.drawCarInformation(g2);

        g2.dispose();
    }
}
