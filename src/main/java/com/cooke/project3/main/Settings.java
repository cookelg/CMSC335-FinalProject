/*
 * File: Settings.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Used mostly to hold the screen settings, time intervals, and sizes
 */
package com.cooke.project3.main;

import java.awt.Point;

/**
 * Settings class provides helper functions for calculating positions and
 * defines constants
 */
public class Settings {
    // Frame rate / time settings
    public static final double FPS = 60; // do not change to zero
    public static final double FRAME_TICK = 1 / FPS; // seconds
    public static final double FRAME_TICK_MILLI = 1_000 * FRAME_TICK; // milli-seconds
    public static final long FRAME_TICK_NANO = 1_000_000 * (long) FRAME_TICK_MILLI; // milli-seconds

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

    public static final int SPAWNER_CAP = 15;

    /**
     * Gets the upper left screen coordinate of the tile that contains the Point
     *
     * @param p the raw coordinates
     * @return the coordinates to the tile that contains the input coordinates
     */
    public static Point getTileUpperLeftCoord(Point p) {
        return new Point(getTileColFromX(p.x) * tileSize, getTileRowFromY(p.y) * tileSize);
    }

    /**
     * Gets onle the x value of the corresponding tile
     *
     * @param x
     * @return
     */
    public static int getTileColFromX(int x) {
        return x / tileSize;
    }

    /**
     * Gets the y value of the corresponding tile
     *
     * @param y
     * @return
     */
    public static int getTileRowFromY(int y) {
        return y / tileSize;
    }

    /**
     * Helper function that instantiates an array that the map tile mappings are
     * placed into
     *
     * @return
     */
    public static int[][] getTileArray() {
        return new int[maxScreenRow][maxScreenCol];
    }
}
