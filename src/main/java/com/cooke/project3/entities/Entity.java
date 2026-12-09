/*
 * File: Entity.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Defines the Abstract Entity class
 */
package com.cooke.project3.entities;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

import javax.imageio.ImageIO;

import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityTimer;
import com.cooke.project3.utils.SpriteState;

/**
 * Abstract Entity class, defines the things that are moving on the live panel,
 * instantiates an Enum map to store entity animation images
 */
public abstract class Entity {
    private final Map<Direction, BufferedImage[]> images = new EnumMap<>(Direction.class);
    protected final Map<Direction, Rectangle> boundingBoxes = new EnumMap<>(Direction.class);
    protected final EntityTimer timer;
    BufferedImage fileNotFound;
    public boolean userSpawned = false;

    public int x;
    public int y;
    public Direction direction; // enum
    public SpriteState state;

    /**
     * Defauly constructor, instantiates the fileNotFound image, instantiates an
     * entity timer
     */
    public Entity() {
        try {
            fileNotFound = ImageIO.read(getClass().getResourceAsStream("/FileNotFound.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.timer = new EntityTimer();
    }

    /**
     * Helper function to load the images into their Enum Map for animations
     *
     * @param d
     * @param bl
     */
    protected void loadImages(Direction d, BufferedImage[] bl) {
        images.put(d, bl);
    }

    /**
     * Helper function to retrieve the appropriate image to play the animation
     *
     * @param d the key to retrieve the appropriate array from the EnumMap
     * @param i the index of the image in the value array
     * @return the image to be drawn
     * @throws IllegalArgumentException if an inapproprate value is provided
     */
    protected BufferedImage getImage(Direction d, int i) throws IllegalArgumentException {
        BufferedImage[] arr = this.images.get(d);
        if (i > arr.length - 1)
            throw new IllegalArgumentException("Index out of range");
        return arr[i];

    }

    /**
     * helper function to retrieve the requested bounding box from its Enum Map
     *
     * @param d key to get the appropriate bounding box
     * @return
     */
    public Rectangle getBoundingBox(Direction d) {
        return boundingBoxes.get(d);
    }

    /**
     * Helper function to set a bounding box to the parameter direction
     *
     * @param d
     * @param rect
     */
    public void setBoundingBox(Direction d, Rectangle rect) {
        this.boundingBoxes.put(d, rect);
    }

    /**
     * gets the entity's current direction
     *
     * @return
     */
    public Direction getDirection() {
        return this.direction;
    }

    /**
     * gets the entity's current state
     *
     * @return
     */
    public SpriteState getState() {
        return this.state;
    }

    /**
     * sets the entity's state
     *
     * @param s
     */
    public void setState(SpriteState s) {
        this.state = s;
    }

    /**
     * sets the entity's direction
     *
     * @param d
     */
    public void setDirection(Direction d) {
        this.direction = d;
    }

    /**
     * abstract update function, used to run all appropriate updates before it is
     * drawn
     */
    public abstract void update();

    /**
     * abstract draw function, used to draw the entity to the live panel
     *
     * @param g2 Graphics2D object passed from the Live Panel
     */
    public abstract void draw(Graphics2D g2);
}
