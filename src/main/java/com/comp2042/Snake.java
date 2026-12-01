package com.comp2042;

import java.awt.Point;
import java.util.List;

/** Connects the snake's movement state to the obstacle field and board renderer. */
public class Snake {
    private final SnakeMovement movement;
    private final Obstacle obstacle;

    /**
     * Creates the starting snake and binds it to the level's obstacles.
     *
     * @param width number of columns
     * @param height number of rows
     * @param noBorder whether wrapping starts enabled
     * @param obstacle obstacle field for the run
     */
    public Snake(int width, int height, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.movement = new SnakeMovement(width, height, noBorder);
    }

    /**
     * Delegates one movement attempt to the model.
     *
     * @param direction direction to attempt
     * @param coin current coin
     * @return true when the move collects the coin
     */
    boolean advance(SnakeMovement.Direction direction, Coin coin) {
        return movement.advance(direction, coin.getPos(), obstacle.getObstacles());
    }

    /**
     * Checks whether the snake occupies a cell.
     *
     * @param cell board cell to test
     * @return true when the cell contains the head or a body segment
     */
    boolean occupies(Point cell) {
        return movement.occupies(cell);
    }

    /** {@return a copied list of segments ordered from tail to neck} */
    public List<Point> getBody() {
        return movement.body();
    }

    /** {@return a copy of the current head position} */
    public Point getHead() {
        return movement.head();
    }

    /** {@return whether a collision has ended the run} */
    public boolean getDead() {
        return movement.isDead();
    }

    /**
     * Updates the temporary wall-wrap effect.
     *
     * @param active whether the Blue coin effect is active
     */
    public void ignoreBorders(boolean active) {
        movement.setWrapPowerUp(active);
    }

    /** {@return the head rotation in degrees} */
    public int getHeadingRotation() {
        return movement.rotation();
    }
}
