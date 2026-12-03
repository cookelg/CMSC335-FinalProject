package com.cooke.project3.tiles;

public enum RoadTiles {
    BARE_ROAD(0),
    CENTERLINE_V(1),
    CENTERLINE_H(2),
    SHOULDER_LEFT(3),
    SHOULDER_RIGHT(4),
    SHOULDER_TOP(5),
    SHOULDER_BOTTOM(6);

    private final int index;

    RoadTiles(int index) {
        this.index = index;
    }

    public int getIndex() {
        return index;
    }

}
