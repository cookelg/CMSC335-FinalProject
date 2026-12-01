package com.cooke.project3.main;

import javax.swing.JFrame;
import javax.swing.JSplitPane;

import com.cooke.project3.entities.CarSpawner;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityCollection;
import com.cooke.project3.utils.EntityDespawner;

public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setTitle("Main");

        EntityCollection entities = new EntityCollection(5);
        EntityDespawner despawner = new EntityDespawner(entities);
        LivePanel livePanel = new LivePanel(entities);
        CarSpawner carSpawner = new CarSpawner(entities, livePanel, Direction.NORTH, livePanel.screenHeight / 2,
                livePanel.screenWidth / 2);
        CarSpawner carSpawner2 = new CarSpawner(entities, livePanel, Direction.SOUTH, livePanel.screenHeight / 2,
                livePanel.screenWidth / 2);

        livePanel.startThread();
        despawner.startThread();
        carSpawner.startThread();
        carSpawner2.startThread();

        StatusPanel statusPanel = new StatusPanel();
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, livePanel, statusPanel);
        window.add(splitPane);
        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
