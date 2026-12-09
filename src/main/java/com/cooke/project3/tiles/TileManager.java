/*
 * File: TileManager.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Tile Manager Class
 */
package com.cooke.project3.tiles;

import java.awt.Graphics2D;
import java.awt.Point;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.locks.ReentrantLock;

import javax.imageio.ImageIO;

import com.cooke.project3.main.Settings;

/**
 * Stores the images for map tiles, controls the locations of the map tiles on
 * screen
 */
public class TileManager {
    Tile[] tiles;
    int[][] tileMap;
    ReentrantLock tileLock = new ReentrantLock();

    /**
     * constructs a new tile manager
     */
    public TileManager() {
        this.tileMap = new int[Settings.maxScreenRow][Settings.maxScreenCol];
        tiles = new Tile[10];
        this.getTileImages();
        this.loadDefaultMap();

    }

    /**
     * Helper method to load the map tile images from the resources folder
     */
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

    /**
     * finds the appropriate tile to the map to be drawn
     *
     * @param x
     * @param y
     * @param tile
     */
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

    /**
     * Save the map to a file so that user altered map will reload with changes on
     * next open
     */
    public void saveMapToFile() {
        int[][] mapCopy;
        try {
            tileLock.lock();
            mapCopy = tileMap;
        } finally {
            tileLock.unlock();
        }
        try {
            Path path = Paths.get("resources/maps/map01.txt");
            BufferedWriter os = Files.newBufferedWriter(path);
            for (int row = 0; row < tileMap.length; row++) {
                for (int col = 0; col < tileMap[row].length; col++) {
                    String num = String.valueOf(mapCopy[row][col]);
                    os.write(num);
                    if (col == tileMap[row].length - 1)
                        os.newLine();
                    else
                        os.write(" ");
                }
            }
            os.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads the saved map from the resources directory
     */
    public void loadDefaultMap() {
        try {
            tileLock.lock();

            InputStream is = getClass().getResourceAsStream("/maps/map01.txt");
            BufferedReader br = new BufferedReader(new InputStreamReader(is));

            for (int row = 0; row < tileMap.length; row++) {
                String line = br.readLine();
                String numbers[] = line.split(" ");
                for (int col = 0; col < tileMap[row].length; col++) {
                    int num = Integer.parseInt(numbers[col]);
                    tileMap[row][col] = num;
                }
            }
            br.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            tileLock.unlock();
        }
    }

    /**
     * Draws each map file in the 2D Array
     *
     * @param g2
     */
    public void draw(Graphics2D g2) {
        try {
            tileLock.lock();
            int ts = Settings.tileSize;
            for (int row = 0; row < tileMap.length; row++) {
                for (int col = 0; col < tileMap[row].length; col++) {
                    g2.drawImage(tiles[tileMap[row][col]].image, col * ts, row * ts, ts, ts, null);
                }
            }
        } finally {
            tileLock.unlock();
        }
    }
}
