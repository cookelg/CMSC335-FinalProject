package com.cooke.project3.utils;

import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import com.cooke.project3.main.Settings;

public class MouseLocationTracker extends MouseAdapter {
    private Point clickedCoords;
    public boolean tileMode = false;

    @Override
    public void mouseClicked(MouseEvent e) {
        this.clickedCoords = new Point(e.getX(), e.getY());
        System.out.println("Extracted Coordinates " + clickedCoords);
    }

}
