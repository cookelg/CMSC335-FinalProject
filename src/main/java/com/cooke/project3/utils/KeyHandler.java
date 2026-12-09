/*
 * File: KeyHandler.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Key handler class, used for testing only
 */
package com.cooke.project3.utils;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * TODO
 */
public class KeyHandler implements KeyListener {
    public boolean upPressed, downPressed, leftPressed, rightPressed;
    public boolean isMoving = false;

    /**
     * TODO
     *
     * @param e
     */
    @Override
    public void keyTyped(KeyEvent e) {

    }

    /**
     * TODO
     *
     * @param e
     */
    @Override
    public void keyPressed(KeyEvent e) {

        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W) {
            isMoving = true;
            upPressed = true;
        }

        if (code == KeyEvent.VK_S) {
            isMoving = true;
            downPressed = true;
        }

        if (code == KeyEvent.VK_A) {
            isMoving = true;
            leftPressed = true;

        }

        if (code == KeyEvent.VK_D) {
            isMoving = true;
            rightPressed = true;
        }
    }

    /**
     * TODO
     *
     * @param e
     */
    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W) {
            isMoving = false;
            upPressed = false;
        }

        if (code == KeyEvent.VK_S) {
            isMoving = false;
            downPressed = false;
        }

        if (code == KeyEvent.VK_A) {
            isMoving = false;
            leftPressed = false;

        }

        if (code == KeyEvent.VK_D) {
            isMoving = false;
            rightPressed = false;
        }

    }
}
