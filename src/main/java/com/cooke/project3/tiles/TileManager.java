package com.cooke.project3.tiles;

import java.awt.Graphics2D;
import java.awt.Point;
import java.io.IOException;
import java.util.concurrent.locks.ReentrantLock;

import javax.imageio.ImageIO;

import com.cooke.project3.main.Settings;

public class TileManager {
    Tile[] tiles;
    int[][] tileMap;
    ReentrantLock tileLock = new ReentrantLock();

    public TileManager() {
        this.tileMap = new int[Settings.maxScreenRow][Settings.maxScreenCol];
        tiles = new Tile[10];
        this.getTileImages();

    }

    public void getTileImages() {
        try {
            tiles[0] = new Tile();
            tiles[0].image = ImageIO.read(getClass().getResourceAsStream("/tiles/tile_bareRoad.png"));

            tiles[1] = new Tile();
            tiles[1].image = ImageIO.read(getClass().getResourceAsStream("/tiles/tile_roadCenterLine.png"));

            tiles[2] = new Tile();
            tiles[2].image = ImageIO.read(getClass().getResourceAsStream("/tiles/tile_roadCenterLine_eb.png"));

            tiles[3] = new Tile();
            tiles[3].image = ImageIO.read(getClass().getResourceAsStream("/tiles/tile_roadShoulderLeft.png"));

            tiles[4] = new Tile();
            tiles[4].image = ImageIO.read(getClass().getResourceAsStream("/tiles/tile_roadShoulderRight.png"));

            tiles[5] = new Tile();
            tiles[5].image = ImageIO.read(getClass().getResourceAsStream("/tiles/tile_roadShoulderTop.png"));

            tiles[6] = new Tile();
            tiles[6].image = ImageIO.read(getClass().getResourceAsStream("/tiles/tile_roadShoulderBottom.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void addTile(int x, int y, RoadTiles tile) {
        try {
            tileLock.lock();
            int row = y / Settings.tileSize;
            int col = x / Settings.tileSize;
            tileMap[row][col] = tile.getIndex();
        } finally {
            tileLock.unlock();
        }
    }

    public void addTile(Point p, RoadTiles tile) {
        try {
            tileLock.lock();
            int col = Settings.getTileColFromX(p.x);
            int row = Settings.getTileRowFromY(p.y);
            tileMap[row][col] = tile.getIndex();
        } finally {
            tileLock.unlock();
        }
    }

    public void draw(Graphics2D g2) {
        try {
            tileLock.lock();
            for (int i = 0; i < tileMap.length; i++) {
                for (int j = 0; j < tileMap[i].length; j++) {
                    g2.drawImage(tiles[tileMap[i][j]].image, j * Settings.tileSize, i *
                            Settings.tileSize,
                            Settings.tileSize, Settings.tileSize, null);
                    // g2.drawImage(tiles[RoadTiles.CENTERLINE_H.getIndex()].image, j *
                    // Settings.tileSize,
                    // i * Settings.tileSize,
                    // Settings.tileSize, Settings.tileSize, null);
                }
            }
        } finally {
            tileLock.unlock();
        }
    }
}
