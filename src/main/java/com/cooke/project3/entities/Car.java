package com.cooke.project3.entities;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import com.cooke.project3.main.LivePanel;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.SpriteState;

public class Car extends Entity {
    private int velocity;
    private final LivePanel lp;
    // TODO: Key handler for testing only
    // private final KeyHandler keyH;

    // public Car(LivePanel lp, KeyHandler keyH) {
    // this.lp = lp;
    // this.keyH = keyH;
    // setDefaultValues();
    // loadImages();
    // }

    public Car(LivePanel lp, int x, int y, Direction direction) {
        this.lp = lp;
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.velocity = 2;
        this.state = SpriteState.MOVING;
        loadImages();
    }

    // TODO: this will change with the actual implementation
    //
    // public void setDefaultValues() {
    // this.x = 100;
    // this.y = 100;
    // this.velocity = 2;
    //
    // // inherited data members
    // this.direction = Direction.NORTH;
    // this.state = SpriteState.STOPPED;
    // }

    public void loadImages() {
        try {
            BufferedImage[] nb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/car_northbound.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/car_northbound_stopped.png")) };
            super.loadImages(Direction.NORTH, nb);

            BufferedImage[] sb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/car_southbound.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/car_southbound_stopped.png")) };
            super.loadImages(Direction.SOUTH, sb);

            BufferedImage[] eb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/car_eastbound.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/car_eastbound_stopped.png")) };
            super.loadImages(Direction.EAST, eb);

            BufferedImage[] wb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/car_westbound.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/car_westbound_stopped.png")) };
            super.loadImages(Direction.WEST, wb);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public BufferedImage getImage(Direction d) {
        try {
            if (this.state == SpriteState.MOVING)
                return super.getImage(d, 0);
            return super.getImage(d, 1);

        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return fileNotFound;
        }
    }

    @Override
    public void update(long timeElapsed) {

        // increment timers
        this.timer.addVirtualMillis(LivePanel.FRAME_TICK_MILLI);
        this.timer.addActualMillis(timeElapsed);

        switch (this.direction) {
            case NORTH:
                if (this.y >= 0)
                    this.y -= this.velocity / 2;
                else {
                    this.state = SpriteState.AT_BOUNDARY;
                }
                break;
            case SOUTH:
                if (this.y < lp.screenHeight - 32)
                    this.y += this.velocity / 2;
                else
                    this.state = SpriteState.AT_BOUNDARY;
                break;
            case EAST:
                if (this.x < lp.screenWidth - 32)
                    this.x += this.velocity / 2;
                else
                    this.state = SpriteState.AT_BOUNDARY;
                break;
            case WEST:
                if (this.x >= 0)
                    this.x -= this.velocity / 2;
                else
                    this.state = SpriteState.AT_BOUNDARY;
                break;
        }

        // TODO: delete these before turn in: KeyHandler
        //
        // if (keyH.upPressed) {
        // this.direction = Direction.NORTH;
        // if (this.y >= 0)
        // this.y -= this.velocity;
        // } else if (keyH.downPressed) {
        // this.direction = Direction.SOUTH;
        // if (this.y < lp.screenHeight - 32)
        // this.y += this.velocity;
        // } else if (keyH.leftPressed) {
        // this.direction = Direction.WEST;
        // if (this.x >= 0)
        // this.x -= this.velocity;
        // } else if (keyH.rightPressed) {
        // this.direction = Direction.EAST;
        // if (this.x < lp.screenWidth - 32)
        // this.x += this.velocity;
        // }

    }

    @Override
    public void draw(Graphics2D g2) {

        BufferedImage image = null;

        image = getImage(this.direction);

        g2.drawImage(image, this.x, this.y, 32, 32, null);

    }
}
