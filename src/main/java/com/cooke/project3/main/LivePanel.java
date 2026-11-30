package com.cooke.project3.main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import com.cooke.project3.utils.EntityTimer;
// TODO: delete this before turn in: KeyHandler
import com.cooke.project3.utils.KeyHandler;

public class LivePanel extends JPanel implements Runnable {

    // Screen Settings
    final int origialTileSize = 16; // 16 x 16 tile
    final int scale = 3;

    final int tileSize = origialTileSize * scale; // 48 x 48 tile
    final int maxScreenCol = 16;
    final int maxScreenRow = 12;
    final int screenWidth = tileSize * maxScreenCol; // 768 pixels
    final int screenHeight = tileSize * maxScreenRow; // 576 pixels

    // TODO: delete this before turn in: KeyHandler
    KeyHandler keyH = new KeyHandler();
    EntityTimer timer = new EntityTimer();

    Thread livePanelThread;

    // used to control the time in the game loop
    public static final int TICK = 60;
    public static final double TIME_SPEED_1X = 1000000000.0 / TICK; // 1 second / 60 frames = 1_000_000_000 ns / 60
                                                                    // frames = 16_666_666.666667 ns / frame
    public static final double TIME_SPEED_2X = 500000000.0 / TICK; // 2x faster speed means 8_333_333.333 ns / frame,
                                                                   // shorter time interval
    public static final double TIME_SPEED_HALF = 2000000000.0 / TICK; // half speed, longer time interval

    // set the rectangles defaule position
    int playerX = 100;
    int playerY = 100;
    int velocity = 2;

    public LivePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);

        // TODO: delete this before turn in: KeyHandler
        this.addKeyListener(keyH);

        this.setFocusable(true);
    }

    public void startThread() {
        livePanelThread = new Thread(this);
        livePanelThread.setName("LivePanel");
        livePanelThread.start();
    }

    @Override
    public void run() {
        // frame rate control uses delta time accumulation
        double deltaTime = TIME_SPEED_1X;
        double intervalAccumulation = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timeElapsed;
        // TODO: make sure to delete this
        long frameCounter = 0;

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
                update();
                repaint();
                // TODO: delete before turn in
                frameCounter++;
                if (frameCounter >= TICK) {
                    System.out.println(timer + "\nActive Threads: " + Thread.activeCount());
                    frameCounter = 0;
                }
                intervalAccumulation--;
            }
        }
    }

    public void update() {
        // TODO: delete these before turn in: KeyHandler
        if (keyH.upPressed == true) {
            playerY -= velocity;
        } else if (keyH.downPressed == true) {
            playerY += velocity;
        } else if (keyH.leftPressed == true) {
            playerX -= velocity;
        } else if (keyH.rightPressed == true) {
            playerX += velocity;
        }
        timer.addVirtualMillis(1000 / TICK);

    }

    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // TODO: delete temporary testing code
        g2.setColor(Color.WHITE);

        g2.fillRect(playerX, playerY, 18, 30);

        g2.dispose();
    }
}
