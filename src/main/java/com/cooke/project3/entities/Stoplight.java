/*
 * File: Stoplight.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Defines a Stoplight entity
 */
package com.cooke.project3.entities;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import com.cooke.project3.main.Settings;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.SpriteState;

/**
 * A 4-way intersection with Stoplight facing in 4 directions, changes color
 * every 5 seconds by default, stops cars when
 * the light is red, assumes right hand side of road drivers
 */
public class Stoplight extends Entity {
    final long secToMilli = 1000;
    final long GREEN_TIMER = 5 * secToMilli;
    int yellowScale = 1;
    long yellowTimer = yellowScale * secToMilli;
    long offTimer = secToMilli / 6;
    long bothRedPause = yellowTimer;

    long currentStateTime = 0;

    boolean verticalTrafficGreen;
    boolean horizontalTrafficGreen;
    boolean verticalTrafficYellow;
    boolean horizontalTrafficYellow;
    boolean verticalTrafficRed;
    boolean horizontalTrafficRed;

    Point centerGridP;
    Point bottomLightP;
    Point rightLightP;
    Point topLightP;
    Point leftLightP;

    BufferedImage[] images = new BufferedImage[4];

    /**
     * Constructs a stoplight, all lights will initialize red, if instatiated with
     * direction set to north or south, north and south will turn green first
     * for northbound and southbound traffic
     *
     * @param x         x position
     * @param y         y position
     * @param direction direction that will turn green first
     */
    public Stoplight(int x, int y, Direction direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.setState(SpriteState.ALL_RED);
        this.verticalTrafficGreen = false;
        this.verticalTrafficYellow = false;
        this.verticalTrafficRed = false;
        this.horizontalTrafficGreen = false;
        this.horizontalTrafficYellow = false;
        this.horizontalTrafficRed = true;
        loadImages();
        loadLights();
        loadBoundingBoxes();
    }

    /**
     * Constructs a stoplight oriented north, north/south traffic will turn green
     * first
     *
     * @param x
     * @param y
     */
    public Stoplight(int x, int y) {
        this.x = x;
        this.y = y;
        this.direction = Direction.NORTH;
        this.setState(SpriteState.ALL_RED);
        this.verticalTrafficGreen = false;
        this.verticalTrafficYellow = false;
        this.verticalTrafficRed = false;
        this.horizontalTrafficGreen = false;
        this.horizontalTrafficYellow = false;
        this.horizontalTrafficRed = true;
        loadImages();
        loadLights();
        loadBoundingBoxes();
    }

    /**
     * Helper function to load images from resources folder
     */
    public void loadImages() {
        try {
            BufferedImage[] nb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_off_N.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_redLight_N.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_yellowLight_N.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_greenLight_N.png"))
            };
            super.loadImages(Direction.NORTH, nb);

            BufferedImage[] sb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_off_S.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_redLight_S.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_yellowLight_S.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_greenLight_S.png"))
            };
            super.loadImages(Direction.SOUTH, sb);

            BufferedImage[] eb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_off_E.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_redLight_E.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_yellowLight_E.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_greenLight_E.png"))
            };
            super.loadImages(Direction.EAST, eb);

            BufferedImage[] wb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_off_W.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_redLight_W.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_yellowLight_W.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_greenLight_W.png"))
            };
            super.loadImages(Direction.WEST, wb);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Helper function to initialize the locations of the stoplight tiles
     */
    public void loadLights() {
        this.centerGridP = Settings.getTileUpperLeftCoord(new Point(x, y));

        int centerX = centerGridP.x;
        int centerY = centerGridP.y;
        int ts = Settings.tileSize;

        this.bottomLightP = new Point(centerX, centerY + ts);
        this.rightLightP = new Point(centerX + ts, centerY);
        this.topLightP = new Point(centerX, centerY - ts);
        this.leftLightP = new Point(centerX - ts, centerY);
    }

    /**
     * Helper function to load the collision detection boxes
     */
    public void loadBoundingBoxes() {
        int centerX = centerGridP.x;
        int centerY = centerGridP.y;
        int ts = Settings.tileSize;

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

    /**
     * Setter function to scale the yellow light timer
     *
     * @param scale
     */
    public void setYellowScale(int scale) {
        int oldScale = this.yellowScale;
        if (scale == 0) {
            if (oldScale < 0) {
                this.yellowScale = -1;
            }
            this.yellowScale = 1;
        } else if (scale > 10)
            this.yellowScale = 10;
        else if (scale < -10)
            this.yellowScale = -10;
        else
            this.yellowScale = scale;
        if (this.yellowScale < 0)
            this.yellowTimer = this.secToMilli / -this.yellowScale;
        else
            this.yellowTimer = this.secToMilli * this.yellowScale;
        if (this.yellowTimer <= 1)
            this.yellowTimer = 2;
        if (this.yellowTimer > this.secToMilli * 15)
            this.yellowTimer = this.secToMilli * 15;
    }

    /**
     * Collision checker and updater, if a car is touching the corresponding
     * direction's bounding box and the light is red, the car's state will be update
     * to STOPPED_AT_LIGHT
     *
     * @param car Car entities are checked in a loop
     * @return true is car is colliding, false if its not
     */
    public boolean checkCarCollision(Car car) {
        // cars outside of a 4 tile radius are passed over
        int limit = Settings.tileSize * 4;
        boolean proximityB = car.distanceFromPoint(this.bottomLightP) <= limit;
        boolean proximityR = car.distanceFromPoint(this.rightLightP) <= limit;
        boolean proximityT = car.distanceFromPoint(this.topLightP) <= limit;
        boolean proximityL = car.distanceFromPoint(this.leftLightP) <= limit;
        boolean closeEnough = proximityB || proximityR || proximityT || proximityL;
        if (closeEnough) {
            Direction carDirection = car.getDirection();
            Rectangle stoplightCollisionBox = this.getBoundingBox(carDirection);
            Rectangle carSensor = car.getBoundingBox(carDirection);
            boolean collision = carSensor.intersects(stoplightCollisionBox);
            if (collision) {
                SpriteState currentLightState = this.getState();
                boolean allRed = currentLightState == SpriteState.ALL_RED;

                if (allRed) {
                    car.setState(SpriteState.STOPPED_FOR_LIGHT);
                    return true;
                }
                boolean vIsGreen = currentLightState == SpriteState.V_TRAFFIC_GREEN;
                boolean vIsYellow = currentLightState == SpriteState.V_TRAFFIC_YELLOW;
                boolean vIsOff = currentLightState == SpriteState.V_TRAFFIC_OFF;
                boolean hIsGreen = currentLightState == SpriteState.H_TRAFFIC_GREEN;
                boolean hIsYellow = currentLightState == SpriteState.H_TRAFFIC_YELLOW;
                boolean hIsOff = currentLightState == SpriteState.H_TRAFFIC_OFF;

                switch (carDirection) {
                    case NORTH:
                    case SOUTH:
                        if (vIsGreen || vIsYellow || vIsOff) {
                            car.setState(SpriteState.MOVING);
                            return false;
                        }
                        if (hIsGreen || hIsYellow || hIsOff) {
                            car.setState(SpriteState.STOPPED_FOR_LIGHT);
                            return true;
                        }
                    case EAST:
                    case WEST:
                        if (hIsGreen || hIsYellow || hIsOff) {
                            car.setState(SpriteState.MOVING);
                            return false;
                        }
                        if (vIsGreen || vIsYellow || vIsOff) {
                            car.setState(SpriteState.STOPPED_FOR_LIGHT);
                            return true;
                        }
                }
            }
            return false;
        }
        return false;
    }

    /**
     * animation method to change the light color, lights will turn off before
     * changing color
     */
    public void updateImageArray() {
        switch (this.getState()) {
            case ALL_RED:
                this.images[0] = super.getImage(Direction.NORTH, 1); // bottom
                this.images[1] = super.getImage(Direction.WEST, 1); // right
                this.images[2] = super.getImage(Direction.SOUTH, 1); // top
                this.images[3] = super.getImage(Direction.EAST, 1); // left
                break;
            case V_TRAFFIC_GREEN:
                this.images[0] = super.getImage(Direction.NORTH, 3); // bottom
                this.images[1] = super.getImage(Direction.WEST, 1); // right
                this.images[2] = super.getImage(Direction.SOUTH, 3); // top
                this.images[3] = super.getImage(Direction.EAST, 1); // left
                break;
            case V_TRAFFIC_YELLOW:
                this.images[0] = super.getImage(Direction.NORTH, 2); // bottom
                this.images[1] = super.getImage(Direction.WEST, 1); // right
                this.images[2] = super.getImage(Direction.SOUTH, 2); // top
                this.images[3] = super.getImage(Direction.EAST, 1); // left
                break;
            case V_TRAFFIC_OFF:
                this.images[0] = super.getImage(Direction.NORTH, 0); // bottom
                this.images[1] = super.getImage(Direction.WEST, 1); // right
                this.images[2] = super.getImage(Direction.SOUTH, 0); // top
                this.images[3] = super.getImage(Direction.EAST, 1); // left
                break;
            case H_TRAFFIC_GREEN:
                this.images[0] = super.getImage(Direction.NORTH, 1); // bottom
                this.images[1] = super.getImage(Direction.WEST, 3); // right
                this.images[2] = super.getImage(Direction.SOUTH, 1); // top
                this.images[3] = super.getImage(Direction.EAST, 3); // left
                break;
            case H_TRAFFIC_YELLOW:
                this.images[0] = super.getImage(Direction.NORTH, 1); // bottom
                this.images[1] = super.getImage(Direction.WEST, 2); // right
                this.images[2] = super.getImage(Direction.SOUTH, 1); // top
                this.images[3] = super.getImage(Direction.EAST, 2); // left
                break;
            case H_TRAFFIC_OFF:
                this.images[0] = super.getImage(Direction.NORTH, 1); // bottom
                this.images[1] = super.getImage(Direction.WEST, 0); // right
                this.images[2] = super.getImage(Direction.SOUTH, 1); // top
                this.images[3] = super.getImage(Direction.EAST, 0); // left
                break;
            default:
                this.images[0] = super.getImage(Direction.NORTH, 1); // bottom
                this.images[1] = super.getImage(Direction.WEST, 1); // right
                this.images[2] = super.getImage(Direction.SOUTH, 1); // top
                this.images[3] = super.getImage(Direction.EAST, 1); // left
                this.setState(SpriteState.ALL_RED);
                break;
        }
        /*
         * individual light states by index:
         * 0 = Off
         * 1 = Red
         * 2 = Yellow
         * 3 = Green
         *
         * Orientation in the returned array:
         * NORTH = Northbound traffic light (bottom)
         * WEST = Westbound traffic light (right)
         * SOUTH = Southbound traffic light (top)
         * EAST = Eastbound traffic light (left)
         */
    }

    /**
     * Overriden update function, contols the light timers
     */
    @Override
    public void update() {
        this.timer.addGameTick(Settings.FRAME_TICK_NANO);
        this.currentStateTime += Settings.FRAME_TICK_MILLI;
        switch (this.getState()) {
            case V_TRAFFIC_GREEN:
                if (this.currentStateTime >= this.GREEN_TIMER) {
                    this.setState(SpriteState.V_TRAFFIC_OFF);
                    currentStateTime = 0;

                    verticalTrafficGreen = false;
                    verticalTrafficYellow = true;
                    verticalTrafficRed = false;
                    horizontalTrafficGreen = false;
                    horizontalTrafficYellow = false;
                    horizontalTrafficRed = false;
                }
                break;
            case V_TRAFFIC_YELLOW:
                if (this.currentStateTime >= this.yellowTimer) {
                    this.setState(SpriteState.V_TRAFFIC_OFF);
                    currentStateTime = 0;

                    verticalTrafficGreen = false;
                    verticalTrafficYellow = false;
                    verticalTrafficRed = true;
                    horizontalTrafficGreen = false;
                    horizontalTrafficYellow = false;
                    horizontalTrafficRed = false;
                }
                break;
            case H_TRAFFIC_GREEN:
                if (this.currentStateTime >= this.GREEN_TIMER) {
                    this.setState(SpriteState.H_TRAFFIC_OFF);
                    currentStateTime = 0;

                    verticalTrafficGreen = false;
                    verticalTrafficYellow = false;
                    verticalTrafficRed = false;
                    horizontalTrafficGreen = false;
                    horizontalTrafficYellow = true;
                    horizontalTrafficRed = false;
                }
                break;
            case H_TRAFFIC_YELLOW:
                if (this.currentStateTime >= this.yellowTimer) {
                    this.setState(SpriteState.H_TRAFFIC_OFF);
                    currentStateTime = 0;

                    verticalTrafficGreen = false;
                    verticalTrafficYellow = false;
                    verticalTrafficRed = false;
                    horizontalTrafficGreen = false;
                    horizontalTrafficYellow = false;
                    horizontalTrafficRed = true;

                }
                break;
            case ALL_RED:
                if (this.currentStateTime >= this.bothRedPause) {
                    if (verticalTrafficRed) {
                        this.setState(SpriteState.H_TRAFFIC_OFF);
                        horizontalTrafficGreen = true;
                        verticalTrafficRed = false;
                    }
                    if (horizontalTrafficRed) {
                        this.setState(SpriteState.V_TRAFFIC_OFF);
                        verticalTrafficGreen = true;
                        horizontalTrafficRed = false;
                    }
                    currentStateTime = 0;
                }
                break;
            case V_TRAFFIC_OFF:
                if (this.currentStateTime >= this.offTimer) {
                    if (verticalTrafficGreen) {
                        this.setState(SpriteState.V_TRAFFIC_GREEN);
                    } else if (verticalTrafficYellow) {
                        this.setState(SpriteState.V_TRAFFIC_YELLOW);
                    } else if (verticalTrafficRed) {
                        this.setState(SpriteState.ALL_RED);
                    } else {
                        this.setState(SpriteState.ALL_RED);
                        verticalTrafficGreen = false;
                        verticalTrafficYellow = false;
                        verticalTrafficRed = false;
                        horizontalTrafficGreen = false;
                        horizontalTrafficYellow = false;
                        horizontalTrafficRed = true;
                    }
                    currentStateTime = 0;
                }
                break;
            case H_TRAFFIC_OFF:
                if (this.currentStateTime >= this.offTimer) {
                    if (horizontalTrafficGreen) {
                        this.setState(SpriteState.H_TRAFFIC_GREEN);
                    } else if (horizontalTrafficYellow) {
                        this.setState(SpriteState.H_TRAFFIC_YELLOW);
                    } else if (horizontalTrafficRed) {
                        this.setState(SpriteState.ALL_RED);
                    } else {
                        this.setState(SpriteState.ALL_RED);
                        verticalTrafficGreen = false;
                        verticalTrafficYellow = false;
                        verticalTrafficRed = false;
                        horizontalTrafficGreen = false;
                        horizontalTrafficYellow = false;
                        horizontalTrafficRed = true;
                    }
                    currentStateTime = 0;
                }
                break;
            default:
                this.setState(SpriteState.ALL_RED);

                verticalTrafficGreen = false;
                verticalTrafficYellow = false;
                verticalTrafficRed = false;
                horizontalTrafficGreen = false;
                horizontalTrafficYellow = false;
                horizontalTrafficRed = true;
                currentStateTime = 0;
        }
    }

    /**
     * Draws stoplights after update
     *
     * @param g2
     */
    @Override
    public void draw(Graphics2D g2) {

        updateImageArray();

        g2.drawImage(images[0], bottomLightP.x, bottomLightP.y, Settings.tileSize, Settings.tileSize, null);
        g2.drawImage(images[1], rightLightP.x, rightLightP.y, Settings.tileSize, Settings.tileSize, null);
        g2.drawImage(images[2], topLightP.x, topLightP.y, Settings.tileSize, Settings.tileSize, null);
        g2.drawImage(images[3], leftLightP.x, leftLightP.y, Settings.tileSize, Settings.tileSize, null);
    }

}
