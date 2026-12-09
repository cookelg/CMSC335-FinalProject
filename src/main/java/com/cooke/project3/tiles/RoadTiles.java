/*
 * File: RoadTiles.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Road tile enum class
 */
package com.cooke.project3.tiles;

/**
 * Enum class used to correlate tile type to the values found in the 2D array
 */
public enum RoadTiles {
    BARE_ROAD(0),
    CENTERLINE_V(1),
    CENTERLINE_H(2),
    SHOULDER_LEFT(3),
    SHOULDER_RIGHT(4),
    SHOULDER_TOP(5),
    SHOULDER_BOTTOM(6);

    private final int index;

    /**
     * Constructs an Enum object with the given value that reads the map tile
     *
     * @param index
     */
    RoadTiles(int index) {
        this.index = index;
    }

    /**
     * returns the corresponding tile type
     *
     * @return
     */
    public int getIndex() {
        return index;
    }

}
