# CMSC335-FinalProject

## AI Use Disclosure

This project used Anthropic's AI coding assistant, Claude Code (the command-line tool), in the limited ways listed below.

### Claude Code (model Claude Opus 5.5)

- **Created `CLAUDE.md`.** This is a configuration file that gives the AI assistant context about the project. It is not part of the program. It summarizes the Project 3 spec and rubric and describes the image assets in `resources/`. At Lawrence's request, the AI checked the `CLAUDE.md` files from Projects 1 and 2 and added their instruction to explain and guide rather than write the solution.
- **Created this disclosure section.** At Lawrence's request, the AI added this section in the same format as the Project 1 and Project 2 READMEs, and keeps it updated with a log of the help it provides.
- **Set up the Maven project.** At Lawrence's request, the AI generated the project with Maven's standard quickstart template (`maven-archetype-quickstart` 1.5, package `com.cooke.project3`), which created `pom.xml`, the `.mvn/` folder, and the template's placeholder `App.java` and `AppTest.java`. It then edited `pom.xml` to set the project URL, use the existing `resources/` folder for the images, turn on all compiler warnings (`-Xlint:all`), and add a way to run the program with `mvn compile exec:java` or `java -jar`. It ran the build, the template's test, and both run commands to check them.
- **Explained how to organize code into packages in Maven.** The AI explained that each package is a folder under `src/main/java` that matches the file's `package` line, that tests go in a matching folder under `src/test/java`, that `pom.xml` doesn't need changes unless the main class moves, and how `public` and package-private access work between packages. It did not create any packages or files.
- **Helped debug image loading.** Lawrence's program crashed at startup with `IllegalArgumentException: input == null!` from `ImageIO.read`. The AI compiled the project and checked which image paths could be found on the classpath with a small test script outside the project. It found that the classpath and `pom.xml` were set up correctly and the sprite paths worked. The crash came from one line in `Entity.java`: the path `"fileNotFound.png"` had no leading `/`, so Java looked for it in the `entities` package folder, and its capitalization didn't match the file `FileNotFound.png`. The AI explained the fix and how to get clearer errors when an image is missing. It did not change any source files.
- **Helped debug a `ScheduledExecutorService` error.** Lawrence's `main` method crashed with an `IllegalArgumentException` from `scheduleWithFixedDelay`. The AI read `Main.java` and `LivePanel.java` and explained the cause: the despawner's delay, `(long) (LivePanel.FRAME_TICK * 15)`, works out to 0.25 seconds, and the cast to `long` cuts it to 0, which `scheduleWithFixedDelay` rejects. It suggested working in milliseconds instead. It also pointed out that an exception thrown inside a scheduled task silently stops that task from running again, that the `while (true)` loop in `main` keeps one CPU core busy, and that a comment on `FRAME_TICK_NANO` says milliseconds. It did not change any source files.

### Summary

The AI has not written any of the program's Java code. The only Java files it created are the Maven template's placeholder `App.java` and `AppTest.java`, which it did not change.

<!-- TODO: Keep this section up to date. If you use AI for anything else later (code review,
     debugging help, explanations, test ideas, documentation), add it here, and say which
     parts you wrote yourself. -->
