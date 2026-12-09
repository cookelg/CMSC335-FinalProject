/*
 * File: Main.java
 * Date: December 8, 2026
 * Author: Lawrence Cooke
 * Purpose: Contains the Main method
 */
package com.cooke.project3.main;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.swing.JFrame;
import javax.swing.JSplitPane;

import com.cooke.project3.panels.LivePanel;
import com.cooke.project3.panels.StatusPanel;
import com.cooke.project3.utils.EntityCollection;
import com.cooke.project3.tasks.EntityDespawner;
import com.cooke.project3.tiles.TileManager;

public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setTitle("Main");

        EntityCollection entities = new EntityCollection(30);
        EntityDespawner despawner = new EntityDespawner(entities);

        TileManager tileM = new TileManager();
        LivePanel livePanel = new LivePanel(entities, tileM);
        ExecutorService displayThread = Executors.newSingleThreadExecutor();
        Future<?> gameLoop = displayThread.submit(livePanel);

        ScheduledExecutorService serviceThread = Executors.newScheduledThreadPool(10);
        Runtime.getRuntime().addShutdownHook(new Thread(serviceThread::shutdown));

        serviceThread.scheduleWithFixedDelay(despawner, 10, (long) (Settings.FRAME_TICK_MILLI * 15),
                TimeUnit.MILLISECONDS);

        StatusPanel statusPanel = new StatusPanel(livePanel, entities, tileM, serviceThread, displayThread, gameLoop);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, livePanel, statusPanel);
        window.add(splitPane);
        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
