package com.cooke.project3.main;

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
    public static final int origialTileSize = 16; // 16 x 16 tile
    public static final int scale = 1;

    public static final int tileSize = origialTileSize * scale; // 48 x 48 tile
    public static final int maxScreenCol = 48;
    public static final int maxScreenRow = 32;
    public static final int screenWidth = tileSize * maxScreenCol; // 768 pixels
    public static final int screenHeight = tileSize * maxScreenRow; // 576 pixels

    // locks for member variables
    private ReentrantLock settingsLock = new ReentrantLock();
    private Condition _needsEmptySpace = settingsLock.newCondition();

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
