# CMSC335-FinalProject

A traffic simulation with a Java Swing interface. Cars drive along a road map and through intersections whose traffic lights change on a timer. Each car's position, speed, distance travelled, and driving time are shown live. You can pause the simulation and add cars, intersections, and road tiles while it runs.

## User Guide

### Requirements

- **Java Development Kit (JDK) 17 or newer.** Check with `java -version`.
- **Apache Maven 3.** Check with `mvn -v`. Maven downloads everything else the project needs the first time you build it, so the first build needs an internet connection.

### Installation

Clone the repository (or download and unzip it) and open a terminal in the project folder:

```bash
git clone https://github.com/cookelg/CMSC335-FinalProject.git
cd CMSC335-FinalProject
```

### Running the application

Run all commands from the project folder.

**Option 1: run with Maven**

```bash
mvn compile exec:java
```

**Option 2: build and run the jar**

```bash
mvn package
java -jar target/CMSC335-FinalProject-1.0-SNAPSHOT.jar
```

The jar contains all of the images and the road map, so after it is built it can be copied and run anywhere Java 17+ is installed.

To run the tests on their own, use `mvn test`. To quit the application, close the window.

### The window

The window is split into two parts:

- **Road view (left).** Shows the road map, the cars, and the traffic lights. The top-left corner lists every car on screen with its X, Y position (in pixels), live speed (mph), distance travelled (metres), time spent driving, and current state (`MOVING`, `STOPPED_FOR_LIGHT`, `STOPPED_FOR_CAR`, or `AT_BOUNDARY`).
- **Control panel (right).** Three groups of buttons, described below.

The divider between the two parts can be dragged to resize them.

### What happens at startup

- Three intersections with traffic lights are placed on the vertical road.
- Car spawners start 2 seconds after launch, then run every 10 seconds. There is 1 northbound spawner, 1 southbound spawner, and 3 each for eastbound and westbound (one per horizontal road). Each run adds 2 cars, each with a random speed between 25 and 35 mph.
- Each traffic light cycles green (5 s) → yellow (1 s) → red, with a 1-second all-red pause before the cross street turns green. The lights flicker off briefly when they change.
- Cars stop instantly at a red light and go on green or yellow. Cars also stop when another car is directly in front of them.
- Cars are removed when they reach the edge of the screen.

The terminal also prints messages as cars are spawned and removed.

### Controls

**Tile dropper (top group)**

| Control | What it does |
| --- | --- |
| **Drop Tiles** (toggle) | Turns tile mode on. While it is on, clicking the road view replaces the clicked square with the selected tile. Click it again to turn tile mode off. |
| Tile buttons (`BARE_ROAD`, `CENTERLINE_V`, `CENTERLINE_H`, `SHOULDER_LEFT`, `SHOULDER_RIGHT`, `SHOULDER_TOP`, `SHOULDER_BOTTOM`) | Choose which tile to place. `BARE_ROAD` is used if none is selected. |

**Entity spawner (middle group)**

| Control | What it does |
| --- | --- |
| **Spawn Cars** (toggle) | While on, clicking the road view adds a car at the clicked square, facing the selected direction, at 25 mph. Up to 10 cars can be added this way at a time. |
| **Spawn Stoplights** (toggle) | While on, clicking the road view adds a new intersection with traffic lights, centred on the clicked square. |
| **Stop Spawners** (toggle) | Stops the automatic car spawners. The button then reads **Start Spawners**; click it again to restart them. |
| Direction buttons (`NORTH`, `SOUTH`, `EAST`, `WEST`) | Choose which way new cars face. `NORTH` is used if none is selected. |

Only one of the tile, car, and stoplight modes can be on at a time. Turning one on turns the others off.

**Simulation controls (bottom group)**

| Control | What it does |
| --- | --- |
| **Kill All Cars** | Removes every car. |
| **Kill All StopLights** | Removes every intersection. Cars then drive straight through. |
| **Save Map** | Saves the current road tiles to `resources/maps/map01.txt`. See the limitations below. |
| Pause / Play button | Shows a pause icon while the simulation runs. Click it to pause everything (cars, lights, timers, and spawners). The icon changes to play; click it again to continue. |

### Limitations

- The screen holds at most 30 entities (cars and intersections together). When it is full, spawners wait until cars leave the screen.
- Buttons pressed while the simulation is paused (for example **Kill All Cars**) take effect when it continues.
- **Save Map** writes to `resources/maps/map01.txt` relative to the folder the program was started from, so it only works when run from the project folder. The application always starts with the map that was built into it, so a saved map appears at the next launch only after rebuilding (`mvn compile` or `mvn package`).
- Speeds are converted at 6.29 pixels per metre, so distances and speeds are approximate.

## AI Use Disclosure

This project used Anthropic's AI coding assistant, Claude Code (the command-line tool), in the limited ways listed below.

### Claude Code (model Claude Opus 5.5)

- **Created `CLAUDE.md`.** This is a configuration file that gives the AI assistant context about the project. It is not part of the program. It summarizes the Project 3 spec and rubric and describes the image assets in `resources/`. At Lawrence's request, the AI checked the `CLAUDE.md` files from Projects 1 and 2 and added their instruction to explain and guide rather than write the solution.
- **Created this disclosure section.** At Lawrence's request, the AI added this section in the same format as the Project 1 and Project 2 READMEs, and keeps it updated with a log of the help it provides.
- **Set up the Maven project.** At Lawrence's request, the AI generated the project with Maven's standard quickstart template (`maven-archetype-quickstart` 1.5, package `com.cooke.project3`), which created `pom.xml`, the `.mvn/` folder, and the template's placeholder `App.java` and `AppTest.java`. It then edited `pom.xml` to set the project URL, use the existing `resources/` folder for the images, turn on all compiler warnings (`-Xlint:all`), and add a way to run the program with `mvn compile exec:java` or `java -jar`. It ran the build, the template's test, and both run commands to check them.
- **Explained how to organize code into packages in Maven.** The AI explained that each package is a folder under `src/main/java` that matches the file's `package` line, that tests go in a matching folder under `src/test/java`, that `pom.xml` doesn't need changes unless the main class moves, and how `public` and package-private access work between packages. It did not create any packages or files.
- **Helped debug image loading.** Lawrence's program crashed at startup with `IllegalArgumentException: input == null!` from `ImageIO.read`. The AI compiled the project and checked which image paths could be found on the classpath with a small test script outside the project. It found that the classpath and `pom.xml` were set up correctly and the sprite paths worked. The crash came from one line in `Entity.java`: the path `"fileNotFound.png"` had no leading `/`, so Java looked for it in the `entities` package folder, and its capitalization didn't match the file `FileNotFound.png`. The AI explained the fix and how to get clearer errors when an image is missing. It did not change any source files.
- **Helped debug a `ScheduledExecutorService` error.** Lawrence's `main` method crashed with an `IllegalArgumentException` from `scheduleWithFixedDelay`. The AI read `Main.java` and `LivePanel.java` and explained the cause: the despawner's delay, `(long) (LivePanel.FRAME_TICK * 15)`, works out to 0.25 seconds, and the cast to `long` cuts it to 0, which `scheduleWithFixedDelay` rejects. It suggested working in milliseconds instead. It also pointed out that an exception thrown inside a scheduled task silently stops that task from running again, that the `while (true)` loop in `main` keeps one CPU core busy, and that a comment on `FRAME_TICK_NANO` says milliseconds. It did not change any source files.
- **Reviewed Lawrence's collision detection code.** The AI read Lawrence's in-progress collision code in `EntityCollection.java`, `Car.java`, `Entity.java`, and `Stoplight.java` and compiled the project. It explained why cars could drive through red lights and why the results depended on the order of cars in the list. The main cause was an `else` in the car-to-car loop that set a car back to `MOVING` whenever any other car wasn't touching it. It also found that the car in front could be set back to `MOVING` while stopped at a light, that the constructor gave north/south cars the horizontal bounding box, that the bounding boxes lose their offsets once a car moves, and that cars were not stopped for the cross street's red light while the other direction's light was yellow or flashing between colors. It also noted that removing items from a list while looping forward over it in `despawn` and `forceDespawn` skips the next item. It suggested an approach where each car's state is worked out again from scratch every frame using a sensing box in front of the car, and described it in pseudocode. It did not change any source files.
- **Reviewed Lawrence's rewritten car-checking logic.** Lawrence rewrote the checks using a front sensor and a body box for each car, and asked for help with the logic. The AI read the new code and `Car.java` and explained four problems. A newly spawned car's `boundingBoxes` entries are `null` until its first `update()`, so checking it first throws a `NullPointerException`. Nothing sets a car back to `MOVING`, so a car stopped behind another car stays stopped forever. The `break` in the car-to-car loop skips the rest of the pairs for that car. The `V_TRAFFIC_OFF` and `H_TRAFFIC_OFF` states aren't handled. It suggested resetting each car to `MOVING` at the start of each frame (except cars at the boundary), placing the boxes in the constructor with the same code `update()` uses, and moving the light rules into a `Stoplight` method to shorten the `switch`. It gave short example snippets but did not change any source files.
- **Reviewed Lawrence's sensor/body bounding-box version of collision detection.** The AI read `Car.java`, `Entity.java`, `Stoplight.java`, and `EntityCollection.java` and explained, mostly as guiding questions, why cars still don't stop for each other. Nothing ever sets `STOPPED_FOR_CAR`. Each check overwrites the car's state, so the last pair checked, and then the stoplight check, decides it. The pair loop only updates car `i`, never car `j`. The other car's sensor and body boxes are looked up using this car's direction. Two "they" variables read `this` instead of `otherCar`. The early `return` for distant cars skips the reset. Line 182 is missing a semicolon, and the `Stoplight` `switch` falls through with no `break`. It suggested splitting detection from the decision: collect "blocked by car" and "blocked by light" for each car, then set the state once per frame. It did not change any source files.
- **Checked whether Lawrence's single-list collision rewrite was on the right track.** Lawrence merged cars and stoplights into one `ArrayList<Entity>` and replaced the old checks with `checkEntityCollision`. The AI read the changes and compiled them (two compile errors: a declaration inside an `if` without braces in `updateEntities`, and `drawEntities` still using the removed `cars`/`stoplights` lists). It said the new `Car.checkEntityCollision` was a good step because it only reports a result and uses the car's own direction for its sensor, and that checking each pair both ways fixed the one-sided loop. It pointed out problems: the `continue` skips a pair unless *both* entities hit each other, so a rear-end never counts; the 2-tile distance shortcut is measured from the stoplight's corner, so a car reaching a light's stop box is too far away to be checked; checking a car against all four stop boxes means it can be stopped by another lane's box; and the remaining state decision still needs to be written. It suggested using `instanceof` instead of `getClass()`, turning the light rules into a method that answers "is this direction stopped?" without changing the car, and setting each car's state once per frame from "blocked by car" and "blocked by light" flags. It described this in words only and did not change any source files.
- **Helped design a method to save the tile map to a text file.** Lawrence decided to stop working on car-to-car collisions (the spawn rate was lowered instead) and asked for help designing `saveMapToFile` in `TileManager.java`, an empty method Lawrence had added next to the `loadMap` method Lawrence wrote. The AI read `TileManager.java`, `Tile.java`, and `RoadTiles.java` and explained the design: the file should use the same format `loadMap` reads (one line per row, numbers separated by spaces); a program can't write into its classpath `resources/` (and can't write inside a jar at all), so saving needs a normal file path, for example one picked with `JFileChooser`; the map should be copied while holding `tileLock`, and the file written after releasing it; it should use try-with-resources with `Files.newBufferedWriter`; and the `IOException` should be passed back to the GUI so it can tell the user. It also pointed out that `loadMap` hides every error with an empty `catch`, splits the line again for every column, doesn't take `tileLock`, and reads `/maps/map01.txt`, which isn't in `resources/`. It gave a pseudocode outline and the names of the library methods to use, and did not write the method or change any source files.
- **Reviewed Lawrence's `saveMapToFile` method.** Lawrence wrote `saveMapToFile` and asked whether the file path was right. The AI read `TileManager.java`, checked how the Save Map button in `StatusPanel.java` calls it, and looked at the empty `resources/maps/map01.txt`. It explained that the leading `/` in `"/resources/maps/map01.txt"` makes it an absolute path from the filesystem root, so the write fails with an exception that gets printed and ignored. Without the slash, the path is relative to the folder the program runs in (the project folder under `mvn exec:java`). It also explained that `loadMap` reads the copy of the map in `target/classes`, which only changes when Maven rebuilds. It found a second bug: `BufferedWriter.write(int)` writes the character with that code, not the digits, so `loadMap` couldn't parse the file. It also suggested copying the map under `tileLock`, using try-with-resources, and creating the `maps` folder if it's missing. It did not change any source files.

- **Added empty Javadoc comment templates.** At Lawrence's request, the AI used a small script (kept outside the project) to add empty Javadoc comment blocks above every class, enum, constructor, and method in the 17 files under `src/main/java`, 125 blocks in all. Each block has a `TODO` placeholder where the description goes, plus empty `@param` tags for each parameter, `@return` for methods that return a value, and `@throws` for exceptions a method declares. The AI wrote no descriptions. Lawrence is writing all of the description text. The AI did not change any code, fields, or the test files, and it checked that the project still compiles. Lawrence then asked for the file header blocks the assignment requires, so the AI added a comment block to the top of all 19 `.java` files (including the two test files) with the file name, `Author: Lawrence Cooke`, today's date (December 8, 2026, filled in at Lawrence's request), and a `TODO` placeholder for the purpose, which Lawrence fills in. The AI also explained the usual conventions for writing Javadoc descriptions (summary sentence, tag wording, and HTML/inline tags) so Lawrence could write them.

- **Wrote the User Guide section of this README.** At Lawrence's request, the AI wrote the project description and the "User Guide" section at the top of this README: requirements, installation, the two ways to run the program, what the window shows, what happens at startup, a table of every control, and the program's limitations. The course spec PDF was not in the repository, so the AI wrote the guide from the source code (mainly `StatusPanel.java`, `EntityCollection.java`, `Stoplight.java`, `Car.java`, `TileManager.java`, and `pom.xml`). It built the jar to check the run commands and that the images and map are packaged inside it. It did not change any source files. The user's guide in the graded project report is a separate deliverable that Lawrence writes.

### Summary

The AI has not written any of the program's Java code. The only Java files it created are the Maven template's placeholder `App.java` and `AppTest.java`, which it did not change. It added empty Javadoc templates and file header blocks (comments only, with no descriptions or purposes) to the project's `.java` files. It also wrote the User Guide section of this README.

<!-- TODO: Keep this section up to date. If you use AI for anything else later (code review,
     debugging help, explanations, test ideas, documentation), add it here, and say which
     parts you wrote yourself. -->
