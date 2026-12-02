package com.cooke.project3.main;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.swing.JFrame;
import javax.swing.JSplitPane;

import com.cooke.project3.panels.LivePanel;
import com.cooke.project3.panels.StatusPanel;
import com.cooke.project3.tasks.CarSpawner;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityCollection;
import com.cooke.project3.tasks.EntityDespawner;

public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setTitle("Main");

        EntityCollection entities = new EntityCollection(5);
        EntityDespawner despawner = new EntityDespawner(entities);
        LivePanel livePanel = new LivePanel(entities);
        CarSpawner carSpawnerNorth = new CarSpawner(entities, livePanel, Direction.NORTH, livePanel.screenHeight / 2,
                livePanel.screenWidth / 2, 15);
        CarSpawner carSpawnerSouth = new CarSpawner(entities, livePanel, Direction.SOUTH, livePanel.screenHeight / 2,
                livePanel.screenWidth / 2, 25);

        StatusPanel statusPanel = new StatusPanel(livePanel, entities);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, livePanel, statusPanel);
        window.add(splitPane);
        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);

        Executor displayThread = Executors.newSingleThreadExecutor();
        ScheduledExecutorService serviceThread = Executors.newScheduledThreadPool(3);

        serviceThread.scheduleWithFixedDelay(despawner, 10, (long) (LivePanel.FRAME_TICK_MILLI * 15),
                TimeUnit.MILLISECONDS);
        serviceThread.scheduleWithFixedDelay(carSpawnerNorth, 0, 1, TimeUnit.SECONDS);
        serviceThread.scheduleWithFixedDelay(carSpawnerSouth, 0, 1, TimeUnit.SECONDS);

        Runtime.getRuntime().addShutdownHook(new Thread(serviceThread::shutdown));
        // frame rate control uses delta time accumulation
        double deltaTime = LivePanel.FRAME_TICK_NANO;
        double intervalAccumulation = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timeElapsed;
        while (true) {
            currentTime = System.nanoTime();
            timeElapsed = currentTime - lastTime;
            intervalAccumulation += timeElapsed / deltaTime;
            lastTime = currentTime;

            if (intervalAccumulation >= 1) {
                // When the appropriate amount of time has passed:
                // 1) update the information for all objects,
                // 2) draw all objects to the screen.
                displayThread.execute(livePanel);

                intervalAccumulation--;
            }
        }
    }
}
