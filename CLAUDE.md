# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## How to help

This is a graded course assignment and the student's own work. Prefer explaining, reviewing, and guiding over writing large portions of the solution unless asked directly. The spec says work not originating from the student is referred for academic integrity review.

**Keep the AI disclosure log current.** `README.md` has an "AI Use Disclosure" section. Whenever you give help in this project (explanations, reviews, debugging, design suggestions, edits to any file, commands run), add or update a bullet under "Claude Code (model …)" in the same session, before finishing your turn. Follow the existing style: a bold one-sentence summary, then plain factual detail that says what the AI did, what it did not change, and which parts Lawrence wrote or fixed. Combine related help into one bullet instead of logging every message, keep the "Summary" paragraph accurate (especially which source files, if any, the AI edited), and add a new subsection if a different tool or model is used.

## Project status

This is the CMSC 335 Project 3 (final project): a Java Swing traffic-simulation GUI. It is a Maven project (Java 17 via `maven.compiler.release`, JUnit 5) generated from `maven-archetype-quickstart` 1.5, package `com.cooke.project3`. `App.java` and `AppTest.java` are still archetype boilerplate.

## Commands

```bash
mvn compile                                   # build (compiles with -Xlint:all; output must have no warnings)
mvn compile exec:java                         # run the app (main class set by the main.class property in pom.xml)
mvn package                                   # build target/CMSC335-FinalProject-1.0-SNAPSHOT.jar
java -jar target/CMSC335-FinalProject-1.0-SNAPSHOT.jar   # run the packaged jar
mvn test                                      # all tests
mvn test -Dtest=AppTest#shouldAnswerWithTrue  # one test method
```

If the class with `main` changes, update the `main.class` property in `pom.xml`; both `exec:java` and the jar manifest read it.

## Assignment requirements (from `docs/CMSC 335 Final.pdf`)

The full spec and grading rubric are in the PDF; read it (`pdftotext -layout "docs/CMSC 335 Final.pdf" -`) before making design decisions. Key constraints that shape the code:

- **Swing GUI** (the rubric grades a Java Swing GUI, even though the spec mentions JavaFX) with event handlers/listeners.
- Panels showing: (1) current time stamp updated every 1 second, (2) real-time traffic lights for three intersections, (3) X, Y position and speed of up to 3 cars traversing the intersections.
- **Each of those components runs in its own thread.** Swing updates from worker threads must be marshalled onto the EDT (`SwingUtilities.invokeLater` / `SwingWorker`).
- Buttons to **start, pause, stop, and continue** the simulation — threads must support pause/resume and clean shutdown, not just start.
- GUI controls to **add more cars and intersections** at runtime, so the car/intersection collections must be thread-safe and dynamically sized.
- Physics: distance = speed × time with consistent, documented units; intersections are 1000 m apart on a straight line; Y = 0 for all positions; cars stop instantly at red and proceed on yellow/green.
- **No compile warnings** (rubric item) — compile with `-Xlint:all` and keep it clean.
- **One class per `.java` file**, each with a header comment block (file name, date, author, purpose).
- **Documentation deliverables (written by the student):** UML class diagram, developer's/user's guide, test plan table `#, Description, Screenshot, PASS/FAIL`, assumptions/limitations, lessons learned. Formatting: 12 pt font, 1-inch margins, double spaced, APA-style labels for figures and tables.

## Assets

`resources/` holds pixel-art PNGs intended for rendering the road view:
- `resources/tiles/` — 16×16 road tiles (bare road, center lines, shoulders on each side).
- `resources/sprites/` — 32×32 car sprites for each direction, each with a `_stopped` variant, plus 16×16 traffic-light sprites (`redLight`, `yellowLight`, `greenLight`, `stoplight_off`, `stoplight_allOn`).

`pom.xml` sets `resources/` (not the default `src/main/resources`) as the resource directory, so its contents land at the classpath root. Load images by classpath, e.g. `getClass().getResource("/sprites/redLight.png")`, not by filesystem path, so they also work from the packaged jar.
