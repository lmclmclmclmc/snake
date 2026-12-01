# COMP2042 Snake Game

This coursework maintains the supplied JavaFX Snake project and adds two obstacle-based levels, optional adaptive speed, and a local personal best for each level.

## GitHub

[Coursework repository](https://github.com/lmclmclmclmc/snake) · [Original starter project](https://github.com/kooitt/CW2026)

## Compilation instructions

Use JDK 17 and open this folder in VS Code. The Maven Wrapper downloads Maven 3.9.9 and the project dependencies on the first build. No separate JavaFX SDK is required.

**macOS or Linux**

```sh
java -version
./mvnw clean verify
./mvnw javafx:run
```

**Windows PowerShell**

```powershell
java -version
.\mvnw.cmd clean verify
.\mvnw.cmd javafx:run
```

Set `JAVA_HOME` to the JDK 17 directory if the terminal selects a different Java installation. If an archive extractor drops the Unix execute bit, run `sh ./mvnw clean verify` or restore it with `chmod +x mvnw`.

The build creates `target/snake-javafx.jar`. Run it with `java -jar target/snake-javafx.jar` on the operating system and CPU architecture that built it. Rebuild from source for a different platform because JavaFX includes platform-specific libraries.

Select a level card to see its map, objective, and personal best, then press **Play**. An arrow key starts movement. The arrow keys steer the snake, **P** toggles pause, **Tab** restarts the level, and **Esc** returns to the menu. The sidebar also has buttons for pause, restart, and return to the menu.

## Implemented and working properly

- **Playable levels.** Classic keeps the original open board and has a 20-coin target. Orchard adds two rows of hedges and a 10-coin target. Maze has narrower passages, a faster base pace, and a 14-coin target.
- **Adaptive speed.** The menu option raises movement speed by 0.75 moves per second after every three coins, capped at an extra three moves per second. Rainbow coins still apply their separate boost until another coin is collected. Restarting clears the progress and temporary boost.
- **Personal bests.** The menu and game show the best score for the selected level. Records survive restarts and are stored in `.comp2042-snake/scores.properties` under the current user's home directory. Fixed and adaptive modes share a best score for each level.
- **Movement and collision fixes.** The input queue accepts one legal turn per tick. The snake checks the final destination after wrapping, distinguishes an occupied body cell from a tail that is moving away, and only grows after a successful move.
- **Run lifecycle.** Restart resets the score, pace, steering, and starting obstacle layout. A finished run stops the timer and updates the result and personal best.
- **Coin and obstacle fixes.** Distinct factory choices make Rainbow coins reachable again. Generated obstacles stay on the board and avoid duplicates, the current coin, and the snake.

## Implemented but not working properly

No failures were found in the tested gameplay and build paths on Apple Silicon macOS. Windows and Linux launch commands are provided for their respective platforms and have not been tested here.

## Features not implemented

An online leaderboard and automatic progression between levels were outside the scope of this version. Records are local, and players choose each level from the menu.

## New Java classes

Production classes are under `src/main/java/com/comp2042/`.

| Class | Responsibility and rationale |
| --- | --- |
| `CoinFactory` | Centralizes coin selection and construction so the controller can handle collection independently. |
| `DirectionValidator`, `Steering` | Validate turns and keep the pending input for each run, replacing shared controller state. |
| `Level`, `GamePace` | Define board layouts and objectives and calculate movement pace independently of the JavaFX clock. |
| `HighScores` | Loads and saves per-level records and keeps the current best in memory if a save fails. |
| `SnakeMovement` | Applies movement, growth, and collision rules independently of graphics so they can be tested in JUnit. |
| `Launcher` | Starts the game from the packaged JavaFX JAR. |

The nine JUnit classes are under `src/test/java/com/comp2042/`.

## Modified Java classes

| Class | Changes and rationale |
| --- | --- |
| `GameController` | Coordinates the run, refreshes the view, and delegates movement, steering, and coin creation to their respective classes. |
| `Game` | Tracks points separately from collected coins. Applies level objectives, obstacle capacity, and the movement pace. |
| `GameView` | Draws a scalable arcade board and a custom jade dragon with directional horns, faceted scales, and a gold tail. A separate sidebar shows score, personal best, and progress, and offers mouse controls. |
| `MainMenuController` | Builds selectable level cards, shows map previews and saved records, and opens the selected run. |
| `Snake` | Wraps the movement model and exposes grid positions and heading to the renderer. |
| `Coin`, `Obstacle` | Avoid occupied cells and keep the board data independent of its theme. Obstacle reset restores the level's original walls. |

The arcade menu shows board previews, best scores, and the adaptive speed option. The in-game stylesheet applies the same palette to the resizable grid, sidebar, and run messages. `pom.xml` and the wrapper files were updated for JDK 17, JUnit, and packaged launch.

`ViewManager` loads the redesigned menu's JavaFX root and surfaces a clear error if the FXML cannot load. Coin subclasses retain their gameplay effects while the view supplies the visual accents. `Main` received documentation updates.

## Tests and verification

`clean verify` passed all 42 JUnit cases on Apple Silicon macOS using JDK 17. Tests cover direction input, growth and collisions, coin selection, obstacle coordinates, map connectivity, level objectives, pace thresholds, and score persistence and recovery. A build from an empty cache and a path containing spaces passed. The packaged JAR opened the menu and entered Maze in a JavaFX smoke test.

## Unexpected problems

- The original direction and coin-selection logic made a reverse turn possible and the Rainbow coin unreachable. Separating those decisions made them easy to reproduce in focused tests.
- After a border wrap, the original movement logic could skip checking the destination for obstacles. The movement model now resolves wrapping before checking collisions.
- The original shaded JAR failed with a missing JavaFX runtime message. `Launcher` provides a regular Java entry point and delegates to the JavaFX application. The updated Wrapper also validates the Maven distribution on download.

See [the class diagram](Design.pdf) and [the Javadoc index](Javadoc/index.html) for the final design and API.
