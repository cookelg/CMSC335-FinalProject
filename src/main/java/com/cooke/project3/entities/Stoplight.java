package com.cooke.project3.entities;

import java.awt.Graphics2D;
import java.awt.Point;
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

    // TODO: delete, redone logic
    long redTimer = 10 * secToMilli;
    boolean greenBeforeOff;
    boolean yellowBeforeOff;
    boolean redBeforeOff;

    Point centerGridP;
    Point bottomLightP;
    Point bottomlightBoundaryP;
    Point rightLightP;
    Point rightlightBoundaryP;
    Point topLightP;
    Point toplightBoundaryP;
    Point leftLightP;
    Point leftlightBoundaryP;

    public Stoplight(int x, int y, Direction direction) {
        this.x = x;
        this.y = y;
        this.centerGridP = Settings.getTileUpperLeftCoord(new Point(x, y));
        this.direction = direction;
        this.setState(SpriteState.REDLIGHT);
        redBeforeOff = true;
        greenBeforeOff = false;
        yellowBeforeOff = false;
        loadImages();
        loadIntersectionPoints();
    }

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

    // TODO: LEFT OFF HERE, DONT COMPILE TILL DONE
    public BufferedImage getImage(Direction d) {
        try {
            switch (this.getState()) {
                case REDLIGHT:
                    return super.getImage(d, 1);
                case YELLOWLIGHT:
                    return super.getImage(d, 2);
                case GREENLIGHT:
                    return super.getImage(d, 3);
                case OFF:
                    return super.getImage(d, 0);
                default:
                    return super.fileNotFound;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return fileNotFound;
        }
    }

    public void loadIntersectionPoints() {
        int centerX = centerGridP.x;
        int centerY = centerGridP.y;
        bottomLightP = new Point(centerX, centerY + 1);
        bottomlightBoundaryP = new Point(centerX + 1, centerY + 2);
        rightLightP = new Point(centerX + 1, centerY);
        rightlightBoundaryP = new Point(centerX + 2, centerY - 1);
        topLightP = new Point(centerX, centerY - 1);
        toplightBoundaryP = new Point(centerX - 1, centerY - 2);
        leftLightP = new Point(centerX - 1, centerY);
        leftlightBoundaryP = new Point(centerX - 2, centerY + 1);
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
            case OFF:
                if (this.currentStateTime >= this.offTimer) {
                    if (horizontalTrafficGreen) {
                        this.setState(SpriteState.H_TRAFFIC_GREEN);
                        currentStateTime = 0;
                    } else if (verticalTrafficGreen) {
                        this.setState(SpriteState.V_TRAFFIC_GREEN);
                        currentStateTime = 0;
                    } else if (horizontalTrafficYellow) {
                        this.setState(SpriteState.H_TRAFFIC_YELLOW);
                        currentStateTime = 0;
                    } else if (verticalTrafficYellow) {
                        this.setState(SpriteState.V_TRAFFIC_YELLOW);
                        currentStateTime = 0;
                    } else if (verticalTrafficRed || horizontalTrafficRed) {
                        this.setState(SpriteState.ALL_RED);
                        currentStateTime = 0;
                    } else {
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

        BufferedImage image = null;

        image = getImage(this.direction);

        g2.drawImage(image, this.x, this.y, Settings.tileSize, Settings.tileSize, null);

    }

}
