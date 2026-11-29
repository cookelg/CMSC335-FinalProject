package com.cooke.project3.utils;

import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public enum StopLightState {
    OFF("/sprites/stoplight_off.png"),
    RED("/sprites/redLight.png"),
    YELLOW("/sprites/yellowLight.png"),
    GREEN("/sprites/greenLight.png"),
    ALL("/sprites/stoplight_allOn.png");

    private BufferedImage imageBuf;

    StopLightState(String spritePath) {
        try {
            this.imageBuf = ImageIO.read(getClass().getResourceAsStream(spritePath));
        } catch (IOException e) {
            e.printStackTrace();
            this.imageBuf = null;
        }
    }

    public BufferedImage getImage() {
        return imageBuf;
    }
}
