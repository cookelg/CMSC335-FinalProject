package com.cooke.project3.entities;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import com.cooke.project3.main.Settings;
import com.cooke.project3.panels.LivePanel;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.SpriteState;

public class Car extends Entity {
    private int velocity;
    private Rectangle frontSensorV;
    private Rectangle carBodyV;
    private Rectangle frontSensorH;
    private Rectangle carBodyH;

    public Car(int x, int y, Direction direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.velocity = 2;
        this.state = SpriteState.MOVING;
        this.frontSensorV = new Rectangle(x + Settings.tileSize / 2, y - 3, 2, 2); // starting traveling north
        this.carBodyV = new Rectangle(x + Settings.tileSize / 4, y, (int) (Settings.tileSize * 0.6), Settings.tileSize);
        this.frontSensorH = new Rectangle(x - 3, y - Settings.tileSize / 2, 2, 2); // configured for east
        this.carBodyH = new Rectangle(x, y - Settings.tileSize / 4, Settings.tileSize, (int) (Settings.tileSize * 0.6));
        this.boundingBoxes = new Rectangle[2];
        loadImages();
    }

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
        if (this.state == SpriteState.MOVING)
            return super.getImage(d, 0);
        return super.getImage(d, 1);
    }

    public Rectangle getBoundingBox() {
        return boundingBoxes[0];
    }

    @Override
    public void update() {

        // increment timers
        this.timer.addVirtualMillis(LivePanel.FRAME_TICK_MILLI);

        if (this.getState() == SpriteState.MOVING) {
            switch (this.direction) {
                case NORTH:
                    if (this.y >= 0)
                        this.y -= this.velocity;
                    else {
                        this.state = SpriteState.AT_BOUNDARY;
                    }
                    this.frontSensorV.setLocation(this.x + Settings.tileSize / 2, this.y - 3);
                    this.boundingBoxes[0] = this.frontSensorV;
                    this.carBodyV.setLocation(this.x + Settings.tileSize / 4, this.y);
                    this.boundingBoxes[1] = this.carBodyV;
                    break;
                case SOUTH:
                    if (this.y < Settings.screenHeight - Settings.tileSize)
                        this.y += this.velocity;
                    else
                        this.state = SpriteState.AT_BOUNDARY;
                    this.frontSensorV.setLocation(this.x + Settings.tileSize / 2, this.y + Settings.tileSize + 3);
                    this.boundingBoxes[0] = this.frontSensorV;
                    this.carBodyV.setLocation(this.x + Settings.tileSize / 4, this.y);
                    this.boundingBoxes[1] = this.carBodyV;
                    break;
                case EAST:
                    if (this.x < Settings.screenWidth - Settings.tileSize)
                        this.x += this.velocity;
                    else
                        this.state = SpriteState.AT_BOUNDARY;
                    this.frontSensorH.setLocation(this.x + Settings.tileSize, this.y + Settings.tileSize / 2);
                    this.boundingBoxes[0] = this.frontSensorH;
                    this.carBodyH.setLocation(this.x, this.y + Settings.tileSize / 4);
                    this.boundingBoxes[1] = this.carBodyH;
                    break;
                case WEST:
                    if (this.x >= 0)
                        this.x -= this.velocity;
                    else
                        this.state = SpriteState.AT_BOUNDARY;
                    this.frontSensorH.setLocation(this.x - 3, this.y + Settings.tileSize / 2);
                    this.boundingBoxes[0] = this.frontSensorH;
                    this.carBodyH.setLocation(this.x, this.y + Settings.tileSize / 4);
                    this.boundingBoxes[1] = this.carBodyH;
                    break;
            }
        }
    }

    @Override
    public void draw(Graphics2D g2) {

        BufferedImage image = null;

        image = getImage(this.direction);

        g2.drawImage(image, this.x, this.y, Settings.tileSize, Settings.tileSize, null);
        g2.setColor(Color.RED);
        g2.draw(frontSensorH);
        g2.draw(carBodyH);
        g2.draw(frontSensorV);
        g2.draw(carBodyV);

    }

    public int getVelocity() {
        return this.velocity;
    }

    public void setVelocity(int velocity) {
        this.velocity = velocity;
    }
}
