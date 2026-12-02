package com.cooke.project3.panels;

import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JPanel;

public class StatusPanel extends JPanel {

    // Screen Settings
    final int origialTileSize = 16; // 16 x 16 tile
    final int scale = 3;

    final int tileSize = origialTileSize * scale; // 48 x 48 tile
    final int maxScreenCol = 4;
    final int maxScreenRow = 12;
    final int screenWidth = tileSize * maxScreenCol; // 768 pixels
    final int screenHeight = tileSize * maxScreenRow; // 576 pixels

    public StatusPanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.WHITE);
        this.setDoubleBuffered(true);
    }
}
