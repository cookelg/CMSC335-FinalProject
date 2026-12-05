package com.cooke.project3.panels;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JToggleButton;

import com.cooke.project3.main.Settings;
import com.cooke.project3.tasks.CarSpawner;
import com.cooke.project3.tiles.RoadTiles;
import com.cooke.project3.tiles.TileManager;
import com.cooke.project3.utils.Direction;
import com.cooke.project3.utils.EntityCollection;

public class StatusPanel extends JPanel implements MouseListener {

    // Tile Dropper
    private final JPanel topPanel = new JPanel(new GridLayout(4, 2));
    private final ButtonGroup tileGroup = new ButtonGroup();
    JToggleButton tBtnTiles = new JToggleButton("Drop Tiles");
    private boolean tileMode = false;
    private Point clickedCoords;
    String selectedTileType = RoadTiles.BARE_ROAD.name();
    ActionListener tileTypeListener = e -> {
        JRadioButton selected = (JRadioButton) e.getSource();
        this.selectedTileType = selected.getText();
        System.out.println("Tile selection changes to " + this.selectedTileType);
    };

    // EntitySpawner
    private final JPanel midPanel = new JPanel(new GridLayout(3, 2));
    private final ButtonGroup spawnGroup = new ButtonGroup();
    JToggleButton tBtnSpawnCar = new JToggleButton("Spawn Cars");
    JToggleButton tBtnSpawnStopLight = new JToggleButton("Spawn Stoplights");
    JToggleButton tBtPlaceCarSpawner = new JToggleButton("Place Car Spawner");
    Direction spawnDirection = Direction.NORTH;
    ActionListener directionListener = e -> {
        JRadioButton selected = (JRadioButton) e.getSource();
        this.spawnDirection = Direction.valueOf(selected.getText());
        System.out.println("SpawnDirection changed to " + this.spawnDirection);
    };
    private boolean carSpawnMode = false;
    private boolean stoplightSpawnMode = false;
    private boolean placeCarSpawnMode = false;
    private ArrayList<ScheduledFuture<?>> carSpawnThreads = new ArrayList<>();

    // Control Buttons
    private final JPanel bottomPanel = new JPanel(new GridLayout(3, 2));
    JButton killAllCars = new JButton("Kill All Cars");
    JButton killAllSpawners = new JButton("Kill All Spawners");
    JButton killAllStopLights = new JButton("Kill All StopLights");
    JButton saveMap = new JButton("Save Map");

    ImageIcon play;
    ImageIcon pause;
    JToggleButton btnPlayPause = new JToggleButton();
    Future<?> gameLoop;
    boolean paused = false;

    int carSpawnerCount = 0;

    private final EntityCollection entities;
    private final TileManager tileM;
    private final LivePanel lp;

    ScheduledExecutorService taskScheduler;
    ExecutorService gameLoopScheduler;

    public StatusPanel(LivePanel lp, EntityCollection entities, TileManager tileM,
            ScheduledExecutorService taskScheduler, ExecutorService gameLoopScheduler, Future<?> gameLoop) {
        this.entities = entities;
        this.lp = lp;
        this.lp.addMouseListener(this);
        this.tileM = tileM;
        this.taskScheduler = taskScheduler;
        this.gameLoopScheduler = gameLoopScheduler;
        this.gameLoop = gameLoop;

        this.setLayout(new GridLayout(3, 1, 10, 10));
        this.setPreferredSize(new Dimension(Settings.screenWidth / 3, Settings.screenHeight));
        this.setBackground(Color.WHITE);
        this.setDoubleBuffered(true);
        this.add(topPanel);
        this.add(midPanel);
        this.add(bottomPanel);

        loadIcons();
        loadTileDropper();
        loadEntitySpawner();
        loadControls();
    }

    private void loadIcons() {
    }

    private void loadTileDropper() {

        this.topPanel.add(tBtnTiles);
        tBtnTiles.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                tBtnTiles.setText("Deactivate Tile Mode");
                if (tBtnSpawnStopLight.isSelected())
                    tBtnSpawnStopLight.doClick();
                if (tBtnSpawnCar.isSelected())
                    tBtnSpawnCar.doClick();
                if (tBtPlaceCarSpawner.isSelected())
                    tBtPlaceCarSpawner.doClick();
                tileMode = true;
            } else {
                tBtnTiles.setText("Drop Tile Mode");
                tileMode = false;
            }
        });

        RoadTiles[] roadTiles = RoadTiles.values();
        for (int i = 0; i < roadTiles.length; i++) {
            tileGroup.add(new JRadioButton(roadTiles[i].name()));
        }
        for (Enumeration<AbstractButton> bt = tileGroup.getElements(); bt.hasMoreElements();) {
            bt.nextElement().addActionListener(tileTypeListener);
        }

        for (Enumeration<AbstractButton> bt = tileGroup.getElements(); bt.hasMoreElements();) {
            topPanel.add(bt.nextElement());
        }
    }

    private void loadEntitySpawner() {
        this.midPanel.add(tBtnSpawnCar);
        tBtnSpawnCar.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                tBtnSpawnCar.setText("Deactivate Car Spawns");
                if (tBtnSpawnStopLight.isSelected())
                    tBtnSpawnStopLight.doClick();
                if (tBtnTiles.isSelected())
                    tBtnTiles.doClick();
                if (tBtPlaceCarSpawner.isSelected())
                    tBtPlaceCarSpawner.doClick();
                carSpawnMode = true;
            } else {
                tBtnSpawnCar.setText("Spawn Cars");
                carSpawnMode = false;
            }
        });

        this.midPanel.add(tBtnSpawnStopLight);
        tBtnSpawnStopLight.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                tBtnSpawnStopLight.setText("Deactivate Stoplight Spawns");
                if (tBtnSpawnCar.isSelected())
                    tBtnSpawnCar.doClick();
                if (tBtnTiles.isSelected())
                    tBtnTiles.doClick();
                if (tBtPlaceCarSpawner.isSelected())
                    tBtPlaceCarSpawner.doClick();
                stoplightSpawnMode = true;
            } else {
                tBtnSpawnStopLight.setText("Spawn Stoplights");
                stoplightSpawnMode = false;
            }
        });

        this.midPanel.add(tBtPlaceCarSpawner);
        tBtPlaceCarSpawner.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                tBtPlaceCarSpawner.setText("Deactivate Car Spawn Placement");
                if (tBtnSpawnCar.isSelected())
                    tBtnSpawnCar.doClick();
                if (tBtnTiles.isSelected())
                    tBtnTiles.doClick();
                if (tBtnSpawnStopLight.isSelected())
                    tBtnSpawnStopLight.doClick();
                placeCarSpawnMode = true;
            } else {
                tBtPlaceCarSpawner.setText("Place Car Spawner");
                placeCarSpawnMode = false;
            }
        });

        Direction[] directions = Direction.values();
        for (int i = 0; i < directions.length; i++) {
            spawnGroup.add(new JRadioButton(directions[i].name()));
        }

        for (Enumeration<AbstractButton> bt = spawnGroup.getElements(); bt.hasMoreElements();) {
            bt.nextElement().addActionListener(directionListener);
        }

        for (Enumeration<AbstractButton> bt = spawnGroup.getElements(); bt.hasMoreElements();) {
            midPanel.add(bt.nextElement());
        }
    }

    public void loadControls() {
        try {
            BufferedImage imgPlay = ImageIO.read(getClass().getResourceAsStream("/icons/play.png"));
            BufferedImage imgPause = ImageIO.read(getClass().getResourceAsStream("/icons/pause.png"));
            play = new ImageIcon(imgPlay);
            pause = new ImageIcon(imgPause);
            btnPlayPause.setIcon(play);
        } catch (IOException e) {
            System.out.println("FileNotFound");
            e.printStackTrace();
        }

        btnPlayPause.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                if (!paused) {
                    btnPlayPause.setIcon(pause);
                    paused = true;
                    taskScheduler.schedule(() -> {
                        gameLoop.cancel(true);
                        entities.togglePause();
                    }, 0, TimeUnit.SECONDS);
                }
            } else {
                if (paused) {
                    paused = false;
                    btnPlayPause.setIcon(play);
                    taskScheduler.schedule(() -> {
                        entities.togglePause();
                        gameLoop = gameLoopScheduler.submit(lp);
                    }, 0, TimeUnit.SECONDS);
                }
            }
        });

        this.bottomPanel.add(killAllCars);
        killAllCars.addActionListener(e -> {
            taskScheduler.schedule(() -> {
                entities.killAllCars();
            }, 0, TimeUnit.SECONDS);
        });

        this.bottomPanel.add(killAllSpawners);
        killAllSpawners.addActionListener(e -> {
            for (ScheduledFuture<?> sf : carSpawnThreads)
                sf.cancel(true);
            carSpawnThreads.clear();
            carSpawnerCount = 0;
        });

        this.bottomPanel.add(killAllStopLights);
        killAllStopLights.addActionListener(e -> {
            taskScheduler.schedule(() -> {
                entities.killAllLights();
            }, 0, TimeUnit.SECONDS);
        });

        this.bottomPanel.add(saveMap);
        saveMap.addActionListener(e -> {
            tileM.saveMapToFile();
        });

        this.bottomPanel.add(btnPlayPause);

    }

    @Override
    public void mouseClicked(MouseEvent e) {
        this.clickedCoords = new Point(e.getX(), e.getY());
        Point p = Settings.getTileUpperLeftCoord(clickedCoords);
        System.out.println("Extracted Coordinates " + clickedCoords);
        if (this.tileMode) {
            taskScheduler.schedule(() -> {
                tileM.addTile(p, RoadTiles.valueOf(selectedTileType));
            }, 0, TimeUnit.SECONDS);
        }
        if (this.carSpawnMode) {
            taskScheduler.schedule(() -> {
                entities.spawnCar(p.x, p.y, spawnDirection, 2);
            }, 0, TimeUnit.SECONDS);
        }
        if (this.stoplightSpawnMode) {
            taskScheduler.schedule(() -> {
                entities.spawnStoplight(p.x, p.y, spawnDirection);
            }, 0, TimeUnit.SECONDS);
        }
        if (this.placeCarSpawnMode) {
            if (carSpawnerCount < Settings.SPAWNER_CAP) {
                CarSpawner cs = new CarSpawner(entities, spawnDirection, p.x, p.y);
                ScheduledFuture<?> sf = taskScheduler.scheduleWithFixedDelay(cs, 0, 10, TimeUnit.SECONDS);
                carSpawnThreads.add(sf);
                carSpawnerCount++;
            }
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }
}
