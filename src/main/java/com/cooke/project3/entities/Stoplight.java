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
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.SpriteState;

public class Stoplight extends Entity {
    long secToMilli = 1000;
    long currentStateTime = 0;
    long greenTimer = 10 * secToMilli;
    long yellowTimer = 2 * secToMilli;
    long offTimer = secToMilli / 4;
    long bothRedPause = yellowTimer;
    boolean verticalTrafficGreen;
    boolean horizontalTrafficGreen;
    boolean verticalTrafficYellow;
    boolean horizontalTrafficYellow;
    boolean verticalTrafficRed;
    boolean horizontalTrafficRed;

    Point centerGridP;
    Point bottomLightP;
    Point bottomLightBoundaryP;
    Point rightLightP;
    Point rightLightBoundaryP;
    Point topLightP;
    Point topLightBoundaryP;
    Point leftLightP;
    Point leftLightBoundaryP;
    Rectangle boundingBoxB;
    Rectangle boundingBoxR;
    Rectangle boundingBoxT;
    Rectangle boundingBoxL;

    BufferedImage[] images = new BufferedImage[4];

    public Stoplight(int x, int y, Direction direction) {
        this.x = x;
        this.y = y;
        this.centerGridP = Settings.getTileUpperLeftCoord(new Point(x, y));
        this.direction = direction;
        this.setState(SpriteState.ALL_RED);
        this.verticalTrafficGreen = false;
        this.verticalTrafficYellow = false;
        this.verticalTrafficRed = false;
        this.horizontalTrafficGreen = false;
        this.horizontalTrafficYellow = false;
        this.horizontalTrafficRed = true;
        loadImages();
        loadIntersectionPoints();
    }

    public void loadImages() {
        try {
            BufferedImage[] nb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_off_S.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_redLight_S.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_yellowLight_S.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_greenLight_S.png"))
            };
            super.loadImages(Direction.NORTH, nb);

            BufferedImage[] sb = {
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_off_N.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_redLight_N.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_yellowLight_N.png")),
                    ImageIO.read(getClass().getResourceAsStream("/sprites/sl_greenLight_N.png"))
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

    public boolean checkCollision(Rectangle rec) {
        for (Rectangle myRec : this.boundingBoxes) {
            if (myRec.intersects(rec))
                return true;
        }
        return false;
    }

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
         * 0 = Northbound traffic light (bottom)
         * 1 = Westbound traffic light (right)
         * 2 = Southbound traffic light (top)
         * 3 = Eastbound traffic light (left)
         */
    }

    public void loadIntersectionPoints() {
        int centerX = centerGridP.x;
        int centerY = centerGridP.y;
        int ts = Settings.tileSize;
        bottomLightP = new Point(centerX, centerY + ts);
        bottomLightBoundaryP = new Point(centerX + Settings.tileSize, centerY + 2 * ts);
        boundingBoxB = new Rectangle(bottomLightBoundaryP, new Dimension(ts, ts));

        rightLightP = new Point(centerX + ts, centerY);
        rightLightBoundaryP = new Point(centerX + 2 * ts, centerY - ts);
        boundingBoxR = new Rectangle(rightLightBoundaryP, new Dimension(ts, ts));

        topLightP = new Point(centerX, centerY - ts);
        topLightBoundaryP = new Point(centerX - ts, centerY - 2 * ts);
        boundingBoxT = new Rectangle(topLightBoundaryP, new Dimension(ts, ts));

        leftLightP = new Point(centerX - ts, centerY);
        leftLightBoundaryP = new Point(centerX - 2 * ts, centerY + ts);
        boundingBoxL = new Rectangle(leftLightBoundaryP, new Dimension(ts, ts));
        this.boundingBoxes = new Rectangle[4];
        this.boundingBoxes[0] = boundingBoxB;
        this.boundingBoxes[1] = boundingBoxR;
        this.boundingBoxes[2] = boundingBoxT;
        this.boundingBoxes[3] = boundingBoxL;
    }

    @Override
    public void update() {
        this.timer.addVirtualMillis(Settings.FRAME_TICK_MILLI);
        this.currentStateTime += Settings.FRAME_TICK_MILLI;
        switch (this.getState()) {
            case V_TRAFFIC_GREEN:
                if (this.currentStateTime >= this.greenTimer) {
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
                if (this.currentStateTime >= this.greenTimer) {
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

    @Override
    public void draw(Graphics2D g2) {

        updateImageArray();

        g2.drawImage(images[0], bottomLightP.x, bottomLightP.y, Settings.tileSize, Settings.tileSize, null);
        g2.drawImage(images[1], rightLightP.x, rightLightP.y, Settings.tileSize, Settings.tileSize, null);
        g2.drawImage(images[2], topLightP.x, topLightP.y, Settings.tileSize, Settings.tileSize, null);
        g2.drawImage(images[3], leftLightP.x, leftLightP.y, Settings.tileSize, Settings.tileSize, null);
        g2.setColor(Color.RED);
        g2.draw(boundingBoxB);
        g2.draw(boundingBoxR);
        g2.draw(boundingBoxT);
        g2.draw(boundingBoxL);

    }

}
