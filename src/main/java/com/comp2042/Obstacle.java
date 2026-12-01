package com.comp2042;

import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Holds fixed level walls and obstacles generated during a run. */
public class Obstacle {
    private static final int MAX_OBSTACLES = 50;
    private final Color color = Color.BLACK;
    private final ArrayList<Point> obstacles = new ArrayList<>();
    private final List<Level.Wall> startingWalls;
    private final int x;
    private final int y;

    /**
     * Creates an empty obstacle field.
     *
     * @param x board width
     * @param y board height
     */
    public Obstacle(int x, int y) {
        this(x, y, List.of());
    }

    /**
     * Creates the obstacle field for the selected level.
     *
     * @param level source of the board dimensions and fixed walls
     */
    public Obstacle(Level level) {
        this(level.width(), level.height(), level.walls());
    }

    /**
     * Sets the dimensions and installs a fixed wall layout.
     *
     * @param x width in cells
     * @param y height in cells
     * @param startingWalls fixed level walls
     */
    private Obstacle(int x, int y, List<Level.Wall> startingWalls) {
        this.x = x;
        this.y = y;
        this.startingWalls = startingWalls;
        reset();
    }

    /**
     * Adds up to the requested number of obstacles on free cells.
     *
     * @param snek snake whose cells must stay free
     * @param coin current coin
     * @param amount maximum number of obstacles to add
     */
    public void newObstacles(Snake snek, Coin coin, int amount) {
        if (amount <= 0 || obstacles.size() >= MAX_OBSTACLES) {
            return;
        }
        Random rnd = new Random();
        int targetSize = Math.min(MAX_OBSTACLES, obstacles.size() + amount);
        int remainingAttempts = x * y * 2;

        while (obstacles.size() < targetSize && remainingAttempts-- > 0) {
            Point candidate = randomPoint(rnd, x, y);
            boolean occupied = coin.getPos().equals(candidate)
                    || snek.occupies(candidate)
                    || obstacles.contains(candidate);
            if (!occupied) {
                obstacles.add(candidate);
            }
        }
    }

    /**
     * Draws a position within the supplied board bounds.
     *
     * @param random random coordinate source
     * @param width board width
     * @param height board height
     * @return an in-bounds grid position
     * @throws IllegalArgumentException if either dimension is nonpositive
     */
    static Point randomPoint(Random random, int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
        return new Point(random.nextInt(width), random.nextInt(height));
    }

    /** {@return the color of obstacle cells} */
    public Color getColor() {
        return color;
    }

    /** {@return the current list of blocked cells} */
    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    /** Removes generated obstacles and restores the level's original walls. */
    public void reset() {
        obstacles.clear();
        for (Level.Wall wall : startingWalls) {
            obstacles.add(new Point(wall.x(), wall.y()));
        }
    }
}
