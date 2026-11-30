package com.cooke.project3.main;

import javax.swing.JFrame;
import javax.swing.JSplitPane;

public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setTitle("Main");

        LivePanel livePanel = new LivePanel();
        StatusPanel statusPanel = new StatusPanel();
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, livePanel, statusPanel);
        window.add(splitPane);
        livePanel.startThread();

        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
