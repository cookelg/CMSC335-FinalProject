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
    public static final int BOUNDING_BOX_SIZE = Settings.tileSize / 4;
    private final Dimension bbDimension = new Dimension(BOUNDING_BOX_SIZE, BOUNDING_BOX_SIZE);
    private int velocity;
    Point bbNorthP = new Point();
    Point bbEastP = new Point();
    Point bbWestP = new Point();
    Point bbSouthP = new Point();

    Rectangle bbNorth = new Rectangle(bbDimension);
    Rectangle bbEast = new Rectangle(bbDimension);
    Rectangle bbWest = new Rectangle(bbDimension);
    Rectangle bbSouth = new Rectangle(bbDimension);

    public Car(int x, int y, Direction direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.velocity = 2;
        this.state = SpriteState.MOVING;
        loadImages();
        updateBoundingBox();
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
    public void updateBoundingBox() {
        int spriteX = this.x;
        int spriteY = this.y;
        int boxSize = BOUNDING_BOX_SIZE;

        switch (this.getDirection()) {
            case NORTH:
                bbNorthP.setLocation(spriteX + boxSize - (boxSize / 2.0), spriteY - boxSize);
                bbEastP.setLocation(spriteX + boxSize - (boxSize / 2.0), spriteY);
                bbWestP.setLocation(spriteX + boxSize - (boxSize / 2.0), spriteY + boxSize * 2.0);
                bbSouthP.setLocation(spriteX + boxSize - (boxSize / 2.0), spriteY + boxSize * 3.0);
                break;
            case SOUTH:
                bbNorthP.setLocation(spriteX + boxSize - (boxSize / 2.0), spriteY);
                bbEastP.setLocation(spriteX + boxSize - (boxSize / 2.0), spriteY + boxSize);
                bbWestP.setLocation(spriteX + boxSize - (boxSize / 2.0), spriteY + boxSize * 3.0);
                bbSouthP.setLocation(spriteX + boxSize - (boxSize / 2.0), spriteY + boxSize * 4.0);
                break;
            case EAST:
                bbNorthP.setLocation(spriteX + boxSize * 3.0, spriteY - boxSize - (boxSize / 2.0));
                bbEastP.setLocation(spriteX + boxSize * 4.0, spriteY - boxSize - (boxSize / 2.0));
                bbWestP.setLocation(spriteX + boxSize, spriteY - boxSize - (boxSize / 2.0));
                bbSouthP.setLocation(spriteX, spriteY - boxSize - (boxSize / 2.0));
                break;
            case WEST:
                bbNorthP.setLocation(spriteX + boxSize * 2.0, spriteY - boxSize - (boxSize / 2.0));
                bbEastP.setLocation(spriteX + boxSize * 3.0, spriteY - boxSize - (boxSize / 2.0));
                bbWestP.setLocation(spriteX, spriteY - boxSize - (boxSize / 2.0));
                bbSouthP.setLocation(spriteX - boxSize, spriteY - boxSize - (boxSize / 2.0));
                break;
        }

        this.bbNorth.setLocation(bbNorthP);
        this.bbEast.setLocation(bbEastP);
        this.bbWest.setLocation(bbWestP);
        this.bbSouth.setLocation(bbSouthP);

        this.setBoundingBox(Direction.NORTH, bbNorth);
        this.setBoundingBox(Direction.EAST, bbEast);
        this.setBoundingBox(Direction.WEST, bbWest);
        this.setBoundingBox(Direction.SOUTH, bbSouth);
    }

    public boolean checkCarCollision(Car otherCar) {
        Direction sensorKey = this.getDirection();
        Direction bodyKey = sensorKey == Direction.NORTH ? Direction.SOUTH : Direction.NORTH;
        boolean collision = false;
        switch (sensorKey) {
            case NORTH:
                bodyKey = Direction.SOUTH;
                break;
            case SOUTH:
                bodyKey = Direction.NORTH;
                break;
            case EAST:
                bodyKey = Direction.WEST;
                break;
            case WEST:
                bodyKey = Direction.EAST;
                break;
        }
        Rectangle mySensor = this.getBoundingBox(sensorKey);
        Rectangle myBody = this.getBoundingBox(bodyKey);
        Rectangle otherSensor = otherCar.getBoundingBox(sensorKey);
        Rectangle otherBody = otherCar.getBoundingBox(bodyKey);

        boolean IhitThem = mySensor.intersects(otherBody);
        boolean theyHitMe = otherSensor.intersects(myBody);
        boolean stoppedByLight = this.getState() == SpriteState.STOPPED_FOR_LIGHT;

        if (IhitThem) {
            this.setState(SpriteState.STOPPED_FOR_CAR);
            collision = true;
        } else if (theyHitMe) {
            otherCar.setState(SpriteState.STOPPED_FOR_CAR);
            collision = true;
        } else if (stoppedByLight) {
            return collision;
        } else
            this.setState(SpriteState.MOVING);
        return collision;
    }

    public BufferedImage getImage(Direction d) {
        if (this.state == SpriteState.MOVING)
            return super.getImage(d, 0);
        return super.getImage(d, 1);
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
                    this.updateBoundingBox();
                    break;
                case SOUTH:
                    if (this.y < Settings.screenHeight - Settings.tileSize)
                        this.y += this.velocity;
                    else
                        this.state = SpriteState.AT_BOUNDARY;
                    this.updateBoundingBox();
                    break;
                case EAST:
                    if (this.x < Settings.screenWidth - Settings.tileSize)
                        this.x += this.velocity;
                    else
                        this.state = SpriteState.AT_BOUNDARY;
                    this.updateBoundingBox();
                    break;
                case WEST:
                    if (this.x >= 0)
                        this.x -= this.velocity;
                    else
                        this.state = SpriteState.AT_BOUNDARY;
                    this.updateBoundingBox();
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
        g2.draw(getBoundingBox(Direction.NORTH));
        g2.setColor(Color.BLUE);
        g2.draw(getBoundingBox(Direction.EAST));
        g2.setColor(Color.GREEN);
        g2.draw(getBoundingBox(Direction.WEST));
        g2.setColor(Color.YELLOW);
        g2.draw(getBoundingBox(Direction.SOUTH));

    }

    public int getVelocity() {
        return this.velocity;
    }

    public void setVelocity(int velocity) {
        this.velocity = velocity;
    }
}
