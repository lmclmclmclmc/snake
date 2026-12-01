package com.comp2042;

import java.util.ArrayList;
import java.util.List;

/** The selectable boards, starting speeds, and win objectives. */
public enum Level {
    /** Original open board with a twenty-coin objective. */
    CLASSIC("Classic", 20, 20, 8.5, 20, "Collect 20 coins on the original open board."),
    /** Slower board with hedges and a ten-coin objective. */
    ORCHARD("Orchard", 18, 16, 6.5, 10, "Collect 10 coins and steer through two rows of hedges."),
    /** Faster board with narrow passages and a fourteen-coin objective. */
    MAZE("Maze", 22, 18, 10.5, 14, "Collect 14 coins on a faster board with narrow passages.");

    private final String title;
    private final int width;
    private final int height;
    private final double speed;
    private final int coinGoal;
    private final String description;

    Level(String title, int width, int height, double speed, int coinGoal, String description) {
        this.title = title;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.coinGoal = coinGoal;
        this.description = description;
    }

    /** {@return the board width in cells} */
    int width() {
        return width;
    }

    /** {@return the board height in cells} */
    int height() {
        return height;
    }

    /** {@return the starting movement rate in moves per second} */
    double speed() {
        return speed;
    }

    /** {@return the level's coin goal before accounting for board capacity} */
    int coinGoal() {
        return coinGoal;
    }

    /** {@return the text describing the level in the menu} */
    String description() {
        return description;
    }

    /**
     * Coordinates of one fixed wall cell.
     *
     * @param x board column
     * @param y board row
     */
    record Wall(int x, int y) {}

    /** {@return the level's immutable list of fixed wall positions} */
    List<Wall> walls() {
        List<Wall> walls = new ArrayList<>();
        switch (this) {
            case CLASSIC -> {
                return List.of();
            }
            case ORCHARD -> {
                verticalWall(walls, 4, 3, 12, 7);
                verticalWall(walls, 13, 3, 12, 7);
            }
            case MAZE -> {
                horizontalWall(walls, 4, 4, 17, 9);
                horizontalWall(walls, 13, 4, 17, 11);
                verticalWall(walls, 6, 5, 12, 8);
                verticalWall(walls, 15, 5, 12, 9);
            }
        }
        return List.copyOf(walls);
    }

    /**
     * Adds a vertical wall with a two-cell opening.
     *
     * @param walls cells collected so far
     * @param x wall column
     * @param start first row
     * @param end last row
     * @param gap first row of the opening
     */
    private static void verticalWall(List<Wall> walls, int x, int start, int end, int gap) {
        for (int y = start; y <= end; y++) {
            if (y != gap && y != gap + 1) {
                walls.add(new Wall(x, y));
            }
        }
    }

    /**
     * Adds a horizontal wall with a two-cell opening.
     *
     * @param walls cells collected so far
     * @param y wall row
     * @param start first column
     * @param end last column
     * @param gap first column of the opening
     */
    private static void horizontalWall(List<Wall> walls, int y, int start, int end, int gap) {
        for (int x = start; x <= end; x++) {
            if (x != gap && x != gap + 1) {
                walls.add(new Wall(x, y));
            }
        }
    }

    /**
     * Provides the label shown in the level selector.
     *
     * @return the level's display name
     */
    @Override
    public String toString() {
        return title;
    }
}
