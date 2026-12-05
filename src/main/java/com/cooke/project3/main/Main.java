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

        // CarSpawner carSpawnerNorth = new CarSpawner(entities, Direction.NORTH,
        // Settings.screenHeight / 2,
        // Settings.screenWidth / 2, 15);
        // CarSpawner carSpawnerSouth = new CarSpawner(entities, Direction.SOUTH,
        // Settings.screenHeight / 2,
        // Settings.screenWidth / 2, 25);

        ExecutorService displayThread = Executors.newSingleThreadExecutor();
        Future<?> gameLoop = displayThread.submit(livePanel);

        ScheduledExecutorService serviceThread = Executors.newScheduledThreadPool(10);
        Runtime.getRuntime().addShutdownHook(new Thread(serviceThread::shutdown));

        serviceThread.scheduleWithFixedDelay(despawner, 10, (long) (Settings.FRAME_TICK_MILLI * 15),
                TimeUnit.MILLISECONDS);
        // serviceThread.scheduleWithFixedDelay(carSpawnerNorth, 0, 1,
        // TimeUnit.SECONDS);
        // serviceThread.scheduleWithFixedDelay(carSpawnerSouth, 0, 1,
        // TimeUnit.SECONDS);

        StatusPanel statusPanel = new StatusPanel(livePanel, entities, tileM, serviceThread, displayThread, gameLoop);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, livePanel, statusPanel);
        window.add(splitPane);
        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);

        // frame rate control uses delta time accumulation
        // double deltaTime = Settings.FRAME_TICK_NANO;
        // double intervalAccumulation = 0;
        // long lastTime = System.nanoTime();
        // long currentTime;
        // long timeElapsed;
        // while (true) {
        // currentTime = System.nanoTime();
        // timeElapsed = currentTime - lastTime;
        // intervalAccumulation += timeElapsed / deltaTime;
        // lastTime = currentTime;
        //
        // if (intervalAccumulation >= 1) {
        // // When the appropriate amount of time has passed:
        // // 1) update the information for all objects,
        // // 2) draw all objects to the screen.
        // displayThread.execute(livePanel);
        //
        // intervalAccumulation--;
        // }
        // }
    }
}
