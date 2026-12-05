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

public abstract class Entity {
    private final Map<Direction, BufferedImage[]> images = new EnumMap<>(Direction.class);
    protected final Map<Direction, Rectangle> boundingBoxes = new EnumMap<>(Direction.class);
    protected final EntityTimer timer;
    BufferedImage fileNotFound;
    public boolean userSpawned = false;

    public int x;
    public int y;
    // TODO: refactor to private, get using getters/setters
    public Direction direction; // enum
    public SpriteState state;

    public Entity() {
        try {
            fileNotFound = ImageIO.read(getClass().getResourceAsStream("/FileNotFound.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.timer = new EntityTimer();
    }

    protected void loadImages(Direction d, BufferedImage[] bl) {
        images.put(d, bl);
    }

    protected BufferedImage getImage(Direction d, int i) throws IllegalArgumentException {
        BufferedImage[] arr = this.images.get(d);
        if (i > arr.length - 1)
            throw new IllegalArgumentException("Index out of range");
        return arr[i];

    }

    public Rectangle getBoundingBox(Direction d) {
        return boundingBoxes.get(d);
    }

    public void setBoundingBox(Direction d, Rectangle rect) {
        this.boundingBoxes.put(d, rect);
    }

    public Direction getDirection() {
        return this.direction;
    }

    public SpriteState getState() {
        return this.state;
    }

    public void setState(SpriteState s) {
        this.state = s;
    }

    public void setDirection(Direction d) {
        this.direction = d;
    }

    public abstract void update();

    public abstract void draw(Graphics2D g2);
}
