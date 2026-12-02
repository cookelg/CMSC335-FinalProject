package com.cooke.project3.panels;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;

import javax.swing.JButton;
import javax.swing.JPanel;

import com.cooke.project3.main.Settings;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityCollection;

public class StatusPanel extends JPanel {

    final int screenWidth = Settings.screenWidth;
    final int screenHeight = Settings.screenHeight;
    JButton jbtn1 = new JButton("BUTTON1");
    JButton jbtn2 = new JButton("SPAWN");
    JButton jbtn3 = new JButton("BUTTON3");
    private final EntityCollection entities;
    private final LivePanel lp;

    public StatusPanel(LivePanel lp, EntityCollection entities) {
        super(new FlowLayout());
        this.entities = entities;
        this.lp = lp;
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.WHITE);
        this.setDoubleBuffered(true);
        jbtn1.addActionListener((ActionEvent e) -> System.out.println("1 PRESSED"));
        jbtn2.addActionListener((ActionEvent e) -> this.entities.spawn(this.lp, 500, 500, Direction.NORTH, 100));
        jbtn3.addActionListener((ActionEvent e) -> System.out.println("3 PRESSED"));
        this.add(jbtn1);
        this.add(jbtn2);
        this.add(jbtn3);
    }
}
