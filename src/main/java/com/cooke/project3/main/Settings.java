package com.cooke.project3.main;

import java.awt.Point;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Settings {
    // TODO: refactor everywhere else
    //
    // Frame rate / time settings
    public static final double FPS = 60; // do not change to zero
    public static final double FRAME_TICK = 1 / FPS; // seconds
    public static final double FRAME_TICK_MILLI = 1000 * FRAME_TICK; // milli-seconds
    public static final double FRAME_TICK_NANO = 1000000 * FRAME_TICK_MILLI; // milli-seconds

    // Screen Settings
    public static final int origialTileSize = 16; // 16 x 16 pixels tile
    public static final int scale = 1;

    public static final int tileSize = origialTileSize * scale; // 16 x 16 tile
    public static final int maxScreenCol = tileSize * 4; // 64 columns
    public static final int maxScreenRow = tileSize * 3; // 48 rows
    // public static final int maxScreenCol = 32; // 64 columns <- for scale 2
    // public static final int maxScreenRow = 24; // 48 rows
    public static final int screenWidth = tileSize * maxScreenCol; // 1024 pixels
    public static final int screenHeight = tileSize * maxScreenRow; // 768 pixels

    // locks for member variables
    private ReentrantLock settingsLock = new ReentrantLock();
    private Condition _needsEmptySpace = settingsLock.newCondition();

    public static Point getTileUpperLeftCoord(Point p) {
        return new Point(getTileColFromX(p.x) * tileSize, getTileRowFromY(p.y) * tileSize);
    }

    public static int getTileColFromX(int x) {
        return x / tileSize;
    }

    public static int getTileRowFromY(int y) {
        return y / tileSize;
    }

    public static int[][] getTileArray() {
        return new int[maxScreenRow][maxScreenCol];
    }

    /*
     * Settings to control:
     * - Car Speed
     * - Stoplight color rates
     * - Car spawn rates
     * - Clear all Cars
     * - Pause/start time
     * - Change time rate
     * - Kill cars
     * - Spawn cars
     * - Kill stop lights
     * - Change entity states
     */

}
