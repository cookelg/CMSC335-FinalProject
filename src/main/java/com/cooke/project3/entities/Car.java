package com.cooke.project3.entities;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import com.cooke.project3.main.Settings;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.SpriteState;

public class Car extends Entity {
    public boolean beingChecked = false;

    // precise car location for better velocity control
    public static final double PIXELS_PER_METER = 6.29;
    public static final double METERS_PER_PIXEL = 1 / 6.29;
    public static final double MPH_CONVERSION = 0.047; // 10 * MPH_CONVERSION equates to 10 mi/h
    public static final double KPH_CONVERSION = 0.03; // 10 * KPH_CONVERSION equates to 10 km/h
    private Point2D carLocation;
    private final double velocity;

    private int frameCounter = 0; // used to calculate actual speed by studying distance traveled every 15 ticks
    private double pixelsTravelled;
    private double actualVelocity = 0;

    private double totalPixelsTravelled = 0;

    // bounding box rectangles
    public static final int BOUNDING_BOX_SIZE = Settings.tileSize / 4;
    private final Dimension bbDimension = new Dimension(BOUNDING_BOX_SIZE, BOUNDING_BOX_SIZE);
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
        this.carLocation = new Point2D.Double((double) x, (double) y);
        this.direction = direction;
        this.velocity = 25 * MPH_CONVERSION; // 25 mi/h default
        this.state = SpriteState.MOVING;
        loadImages();
        updateBoundingBox();
    }

    public Car(int x, int y, Direction direction, int MPH) {
        this.x = x;
        this.y = y;
        this.carLocation = new Point2D.Double((double) x, (double) y);
        this.direction = direction;
        this.velocity = MPH * MPH_CONVERSION; // 25 mi/h default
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

    public void updateBoundingBox() {
        int spriteX = this.x;
        int spriteY = this.y;
        int boxSize = BOUNDING_BOX_SIZE;

        switch (this.getDirection()) {
            case NORTH:
                bbNorthP.setLocation(spriteX + boxSize + (boxSize / 2.0), spriteY - boxSize);
                bbEastP.setLocation(spriteX + boxSize + (boxSize / 2.0), spriteY);
                bbWestP.setLocation(spriteX + boxSize + (boxSize / 2.0), spriteY + boxSize * 2.0);
                bbSouthP.setLocation(spriteX + boxSize + (boxSize / 2.0), spriteY + boxSize * 3.0);
                break;
            case SOUTH:
                bbNorthP.setLocation(spriteX + boxSize + (boxSize / 2.0), spriteY);
                bbEastP.setLocation(spriteX + boxSize + (boxSize / 2.0), spriteY + boxSize);
                bbWestP.setLocation(spriteX + boxSize + (boxSize / 2.0), spriteY + boxSize * 3.0);
                bbSouthP.setLocation(spriteX + boxSize + (boxSize / 2.0), spriteY + boxSize * 4.0);
                break;
            case EAST:
                bbNorthP.setLocation(spriteX + boxSize * 3.0, spriteY + boxSize + (boxSize / 2.0));
                bbEastP.setLocation(spriteX + boxSize * 4.0, spriteY + boxSize + (boxSize / 2.0));
                // bbWestP.setLocation(spriteX + boxSize, spriteY + boxSize + (boxSize / 2.0));
                // bbSouthP.setLocation(spriteX, spriteY + boxSize + (boxSize / 2.0));
                bbWestP.setLocation(spriteX, spriteY + boxSize + (boxSize / 2.0));
                bbSouthP.setLocation(spriteX + boxSize, spriteY + boxSize + (boxSize / 2.0));
                break;
            case WEST:
                bbNorthP.setLocation(spriteX + boxSize * 2.0, spriteY + boxSize + (boxSize / 2.0));
                bbEastP.setLocation(spriteX + boxSize * 3.0, spriteY + boxSize + (boxSize / 2.0));
                // bbWestP.setLocation(spriteX, spriteY + boxSize + (boxSize / 2.0));
                // bbSouthP.setLocation(spriteX - boxSize, spriteY + boxSize + (boxSize / 2.0));
                bbWestP.setLocation(spriteX - boxSize, spriteY + boxSize + (boxSize / 2.0));
                bbSouthP.setLocation(spriteX, spriteY + boxSize + (boxSize / 2.0));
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

    public BufferedImage getImage(Direction d) {
        if (this.state == SpriteState.MOVING)
            return super.getImage(d, 0);
        return super.getImage(d, 1);
    }

    public boolean checkFrontCollisionWith(Entity entity) {
        if (distanceFromCar(entity) <= Settings.tileSize * 4) {
            Rectangle mySensor = this.getBoundingBox(this.getDirection());
            for (Rectangle theirBody : entity.boundingBoxes.values()) {
                if (mySensor.intersects(theirBody))
                    return true;
            }
            return false;
        }
        return false;
    }

    public boolean checkFrontCollisionWithCar(Car otherCar) {
        if (distanceFromCar(otherCar) <= Settings.tileSize * 4) {
            Rectangle mySensor = this.getBoundingBox(this.getDirection());
            Rectangle[] theirBodyParts = new Rectangle[3];
            switch (otherCar.getDirection()) {
                case NORTH:
                    theirBodyParts[0] = (otherCar.getBoundingBox(Direction.EAST));
                    theirBodyParts[1] = (otherCar.getBoundingBox(Direction.WEST));
                    theirBodyParts[2] = (otherCar.getBoundingBox(Direction.SOUTH));
                    break;
                case SOUTH:
                    theirBodyParts[0] = (otherCar.getBoundingBox(Direction.NORTH));
                    theirBodyParts[1] = (otherCar.getBoundingBox(Direction.EAST));
                    theirBodyParts[2] = (otherCar.getBoundingBox(Direction.WEST));
                    break;
                case EAST:
                    theirBodyParts[0] = (otherCar.getBoundingBox(Direction.NORTH));
                    theirBodyParts[1] = (otherCar.getBoundingBox(Direction.WEST));
                    theirBodyParts[2] = (otherCar.getBoundingBox(Direction.SOUTH));
                    break;
                case WEST:
                    theirBodyParts[0] = (otherCar.getBoundingBox(Direction.NORTH));
                    theirBodyParts[1] = (otherCar.getBoundingBox(Direction.EAST));
                    theirBodyParts[2] = (otherCar.getBoundingBox(Direction.SOUTH));
                    break;
            }
            for (Rectangle theirBody : theirBodyParts) {
                if (mySensor.intersects(theirBody))
                    return true;
            }
            return false;
        }
        return false;
    }

    public boolean checkBodyCollisionFromOther(Car otherCar) {
        // only check cars from withing a 4 tile radius
        if (distanceFromCar(otherCar) <= Settings.tileSize * 4) {
            Rectangle otherSensor = otherCar.getBoundingBox(otherCar.getDirection());
            Rectangle[] myBodyParts = new Rectangle[3];
            // the cars body is all rectangles that are not the sensor
            switch (this.getDirection()) {
                case NORTH:
                    myBodyParts[0] = (this.getBoundingBox(Direction.EAST));
                    myBodyParts[1] = (this.getBoundingBox(Direction.WEST));
                    myBodyParts[2] = (this.getBoundingBox(Direction.SOUTH));
                    break;
                case SOUTH:
                    myBodyParts[0] = (this.getBoundingBox(Direction.NORTH));
                    myBodyParts[1] = (this.getBoundingBox(Direction.EAST));
                    myBodyParts[2] = (this.getBoundingBox(Direction.WEST));
                    break;
                case EAST:
                    myBodyParts[0] = (this.getBoundingBox(Direction.NORTH));
                    myBodyParts[1] = (this.getBoundingBox(Direction.WEST));
                    myBodyParts[2] = (this.getBoundingBox(Direction.SOUTH));
                    break;
                case WEST:
                    myBodyParts[0] = (this.getBoundingBox(Direction.NORTH));
                    myBodyParts[1] = (this.getBoundingBox(Direction.EAST));
                    myBodyParts[2] = (this.getBoundingBox(Direction.SOUTH));
                    break;
            }
            for (Rectangle myBody : myBodyParts) {
                if (otherSensor.intersects(myBody))
                    return true;
            }
            return false;
        }
        return false;
    }

    public double distanceFromCar(Entity entity) {

        int dX = this.x - entity.x;
        int dY = this.y - entity.y;
        return Math.sqrt((double) (dX * dX) + (double) (dY * dY));
    }

    public double distanceFromPoint(Point p) {

        int dX = this.x - p.x;
        int dY = this.y - p.y;
        return Math.sqrt((double) (dX * dX) + (double) (dY * dY));
    }

    @Override
    public void update() {

        // increment timers
        this.timer.addGameTick(Settings.FRAME_TICK_NANO);
        double preciseX = carLocation.getX();
        double preciseY = carLocation.getY();

        if (this.getState() == SpriteState.MOVING) {
            this.pixelsTravelled += this.velocity;
            this.totalPixelsTravelled += this.velocity;
            switch (this.direction) {
                case NORTH:
                    if (this.y >= 0) {
                        preciseY -= this.velocity;
                        this.y = (int) preciseY;
                    } else {
                        this.state = SpriteState.AT_BOUNDARY;
                    }
                    break;
                case SOUTH:
                    if (this.y < Settings.screenHeight - Settings.tileSize) {
                        preciseY += this.velocity;
                        this.y = (int) preciseY;
                    } else
                        this.state = SpriteState.AT_BOUNDARY;
                    break;
                case EAST:
                    if (this.x < Settings.screenWidth - Settings.tileSize) {
                        preciseX += this.velocity;
                        this.x = (int) preciseX;
                    } else
                        this.state = SpriteState.AT_BOUNDARY;
                    break;
                case WEST:
                    if (this.x >= 0) {
                        preciseX -= this.velocity;
                        this.x = (int) preciseX;
                    } else
                        this.state = SpriteState.AT_BOUNDARY;
                    break;
            }
            this.carLocation.setLocation(preciseX, preciseY);
            this.updateBoundingBox();
        }
        this.frameCounter++;
        if (frameCounter >= 5) {
            this.actualVelocity = pixelsTravelled / frameCounter;
            this.frameCounter = 0;
            this.pixelsTravelled = 0;
        }
    }

    @Override
    public void draw(Graphics2D g2) {

        BufferedImage image = null;

        image = getImage(this.direction);

        g2.drawImage(image, this.x, this.y, Settings.tileSize, Settings.tileSize, null);
    }

    @Override
    public String toString() {
        return String.format("Car: (%d, %d), live speed: %d MPH, distance: %.2f m, time driving: %s, Current State: %s",
                this.x, this.y, getLiveMPH(), getMetersTravelled(), this.timer, this.getState());
    }

    public double getMetersTravelled() {
        return this.totalPixelsTravelled * METERS_PER_PIXEL;

    }

    public double getVelocity() {
        return this.velocity;
    }

    public int getLiveMPH() {
        return (int) Math.round(this.actualVelocity / MPH_CONVERSION);
    }

}

enum SpawnType {
    USER, SPAWNER;
}
