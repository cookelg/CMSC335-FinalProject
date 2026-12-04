package com.cooke.project3.entities;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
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

    public Car(int x, int y, Direction direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.velocity = 2;
        this.state = SpriteState.MOVING;
        loadImages();
        loadBoundingBoxes();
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

    // TODO: left off here, still matches Lights
    public void loadBoundingBoxes() {
        int spriteX = this.x;
        int spriteY = this.y;
        int ts = Settings.tileSize;
        int boxSize = ts / 4;

        Point bbNorthP;
        Point bbEastP;
        Point bbWestP;
        Point bbSouthP;

        Rectangle bbNorth;
        Rectangle bbEast;
        Rectangle bbWest;
        Rectangle bbSouth;

        Dimension rectDim = new Dimension(boxSize, boxSize);

        switch (this.getDirection()) {
            case NORTH:
                bbNorthP = new Point(spriteX + boxSize - (boxSize / 2), spriteY - boxSize);
                bbEastP = new Point(spriteX + boxSize - (boxSize / 2), spriteY);
                bbWestP = new Point(spriteX + boxSize - (boxSize / 2), spriteY + boxSize * 2);
                bbSouthP = new Point(spriteX + boxSize - (boxSize / 2), spriteY + boxSize * 3);
                break;
            case SOUTH:
                bbNorthP = new Point(spriteX + boxSize - (boxSize / 2), spriteY);
                bbEastP = new Point(spriteX + boxSize - (boxSize / 2), spriteY + boxSize);
                bbWestP = new Point(spriteX + boxSize - (boxSize / 2), spriteY + boxSize * 3);
                bbSouthP = new Point(spriteX + boxSize - (boxSize / 2), spriteY + boxSize * 4);
                break;
            case EAST:
                bbNorthP = new Point(spriteX + boxSize * 3, spriteY - boxSize - (boxSize / 2));
                bbEastP = new Point(spriteX + boxSize * 4, spriteY - boxSize - (boxSize / 2));
                bbWestP = new Point(spriteX + boxSize, spriteY - boxSize - (boxSize / 2));
                bbSouthP = new Point(spriteX, spriteY - boxSize - (boxSize / 2));
                break;
            case WEST:
                bbNorthP = new Point(spriteX + boxSize * 2, spriteY - boxSize - (boxSize / 2));
                bbEastP = new Point(spriteX + boxSize * 3, spriteY - boxSize - (boxSize / 2));
                bbWestP = new Point(spriteX, spriteY - boxSize - (boxSize / 2));
                bbSouthP = new Point(spriteX - boxSize, spriteY - boxSize - (boxSize / 2));
                break;
        }

        this.setBoundingBox(Direction.NORTH, );
        this.frontSensorV = new Rectangle(x + Settings.tileSize / 2, y - 3, 2, 2); // starting traveling north
        this.carBodyV = new Rectangle(x + Settings.tileSize / 4, y, (int) (Settings.tileSize * 0.6), Settings.tileSize);
        this.frontSensorH = new Rectangle(x - 3, y - Settings.tileSize / 2, 2, 2); // configured for east
        this.carBodyH = new Rectangle(x, y - Settings.tileSize / 4, Settings.tileSize, (int) (Settings.tileSize * 0.6));

        Point bottomLightBoundaryP = new Point(centerX + Settings.tileSize, centerY + 2 * ts);
        Rectangle boundingBoxB = new Rectangle(bottomLightBoundaryP, new Dimension(ts, ts));

        Point rightLightBoundaryP = new Point(centerX + 2 * ts, centerY - ts);
        Rectangle boundingBoxR = new Rectangle(rightLightBoundaryP, new Dimension(ts, ts));

        Point topLightBoundaryP = new Point(centerX - ts, centerY - 2 * ts);
        Rectangle boundingBoxT = new Rectangle(topLightBoundaryP, new Dimension(ts, ts));

        Point leftLightBoundaryP = new Point(centerX - 2 * ts, centerY + ts);
        Rectangle boundingBoxL = new Rectangle(leftLightBoundaryP, new Dimension(ts, ts));
        this.boundingBoxes.put(Direction.NORTH, boundingBoxB);
        this.boundingBoxes.put(Direction.WEST, boundingBoxR);
        this.boundingBoxes.put(Direction.SOUTH, boundingBoxT);
        this.boundingBoxes.put(Direction.EAST, boundingBoxL);
    }

    public boolean checkCarCollision(Direction d, Rectangle carSensor) {
        Rectangle stoplightCollisionBox = this.getBoundingBox(d);
        boolean collision = carSensor.intersects(stoplightCollisionBox);
        if (collision) {
            SpriteState currentLightState = this.getState();
            boolean allRed = currentLightState == SpriteState.ALL_RED;

            if (allRed)
                return true;

            boolean vIsGreen = currentLightState == SpriteState.V_TRAFFIC_GREEN;
            boolean vIsYellow = currentLightState == SpriteState.V_TRAFFIC_YELLOW;
            boolean hIsGreen = currentLightState == SpriteState.H_TRAFFIC_GREEN;
            boolean hIsYellow = currentLightState == SpriteState.H_TRAFFIC_YELLOW;

            switch (d) {
                case NORTH:
                case SOUTH:
                    if (vIsGreen || vIsYellow)
                        return false;
                    if (hIsGreen || hIsYellow)
                        return true;
                case EAST:
                case WEST:
                    if (hIsGreen || hIsYellow)
                        return false;
                    if (vIsGreen || vIsYellow)
                        return true;
            }
        }
        return false;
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
