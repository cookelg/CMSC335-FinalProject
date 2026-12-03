package com.cooke.project3.panels;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Enumeration;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.swing.AbstractButton;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JToggleButton;

import com.cooke.project3.main.Settings;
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
        selectedTileType = selected.getText();
        System.out.println("Tile selection changes to " + selectedTileType);
    };

    // EntitySpawner
    private final JPanel midPanel = new JPanel(new GridLayout(3, 2));
    private final ButtonGroup spawnGroup = new ButtonGroup();
    JToggleButton tBtnSpawnCar = new JToggleButton("Spawn Cars");
    JToggleButton tBtnSpawnStopLight = new JToggleButton("Spawn Stoplights");
    ActionListener directionListener = e -> {
        JRadioButton selected = (JRadioButton) e.getSource();
        spawnDirection = Direction.valueOf(selected.getText());
        System.out.println("SpawnDirection changed to " + selectedTileType);
    };
    Direction spawnDirection = Direction.NORTH;
    private boolean carSpawnMode = false;
    private boolean stoplightSpawnMode = false;

    private final EntityCollection entities;
    private final TileManager tileM;
    private final LivePanel lp;
    private final JPanel bottomPanel = new JPanel(new FlowLayout());

    ScheduledExecutorService serviceThread;

    public StatusPanel(LivePanel lp, EntityCollection entities, TileManager tileM,
            ScheduledExecutorService serviceThread) {
        this.entities = entities;
        this.lp = lp;
        this.lp.addMouseListener(this);
        this.tileM = tileM;
        this.serviceThread = serviceThread;

        this.setLayout(new GridLayout(3, 1, 10, 10));
        this.setPreferredSize(new Dimension(Settings.screenWidth / 3, Settings.screenHeight));
        this.setBackground(Color.WHITE);
        this.setDoubleBuffered(true);
        this.add(topPanel);
        this.add(midPanel);
        this.add(bottomPanel);

        loadTileDropper();
        loadEntitySpawner();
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
                stoplightSpawnMode = true;
            } else {
                tBtnSpawnStopLight.setText("Spawn Stoplights");
                stoplightSpawnMode = false;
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

    @Override
    public void mouseClicked(MouseEvent e) {
        this.clickedCoords = new Point(e.getX(), e.getY());
        System.out.println("Extracted Coordinates " + clickedCoords);
        if (this.tileMode) {
            Point tileP = Settings.getTileUpperLeftCoord(clickedCoords);
            serviceThread.schedule(() -> {
                tileM.addTile(tileP, RoadTiles.valueOf(selectedTileType));
            }, 0, TimeUnit.SECONDS);
        }
        if (this.carSpawnMode) {
            Point carP = Settings.getTileUpperLeftCoord(clickedCoords);
            serviceThread.schedule(() -> {
                entities.spawn(carP.x, carP.y, spawnDirection, 2);
                ;
            }, 0, TimeUnit.SECONDS);
        }
        if (this.stoplightSpawnMode) {
            Point slP = Settings.getTileUpperLeftCoord(clickedCoords);
            System.out.println("Stoplight Spawned at " + slP);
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
