package com.cooke.project3.entities;

import java.awt.Graphics2D;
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
    long redTimer = 10 * secToMilli;
    long offTimer = secToMilli / 2;
    boolean greenBeforeOff;
    boolean yellowBeforeOff;
    boolean redBeforeOff;

    public Stoplight(int x, int y, Direction direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.setState(SpriteState.REDLIGHT);
        redBeforeOff = true;
        greenBeforeOff = false;
        yellowBeforeOff = false;
        loadImages();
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

    @Override
    public void update() {
        this.timer.addVirtualMillis(Settings.FRAME_TICK_MILLI);
        this.currentStateTime += Settings.FRAME_TICK_MILLI;
        switch (this.getState()) {
            case REDLIGHT:
                if (this.currentStateTime >= this.redTimer) {
                    this.setState(SpriteState.OFF);
                    currentStateTime = 0;
                    redBeforeOff = true;
                }
                break;
            case YELLOWLIGHT:
                if (this.currentStateTime >= this.yellowTimer) {
                    this.setState(SpriteState.OFF);
                    currentStateTime = 0;
                    yellowBeforeOff = true;
                }
                break;
            case GREENLIGHT:
                if (this.currentStateTime >= this.greenTimer) {
                    this.setState(SpriteState.OFF);
                    currentStateTime = 0;
                    greenBeforeOff = true;
                }
                break;
            case OFF:
                if (this.currentStateTime >= this.offTimer) {
                    if (redBeforeOff) {
                        this.setState(SpriteState.GREENLIGHT);
                        redBeforeOff = false;
                        greenBeforeOff = true;
                        currentStateTime = 0;
                    } else if (greenBeforeOff) {
                        this.setState(SpriteState.YELLOWLIGHT);
                        greenBeforeOff = false;
                        yellowBeforeOff = true;
                        currentStateTime = 0;
                    } else if (yellowBeforeOff) {
                        this.setState(SpriteState.REDLIGHT);
                        yellowBeforeOff = false;
                        redBeforeOff = true;
                        currentStateTime = 0;
                    } else {
                        this.setState(SpriteState.DEFAULT);
                        currentStateTime = 0;
                    }
                }
                break;
            default:
                this.setState(SpriteState.DEFAULT);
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
