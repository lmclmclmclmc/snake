package com.comp2042;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.awt.Point;
import java.util.List;

/** Connects the snake's movement state to obstacles and its JavaFX sprites. */
public class Snake {
    private final SnakeMovement movement;
    private final Obstacle obstacle;
    private final ImageView imageHead = new ImageView(new Image("resources/views/res/snakehead.png"));
    private final ImageView imageBody = new ImageView(new Image("resources/views/res/snakebody.png"));
    private final ImageView imageTurn = new ImageView(new Image("resources/views/res/snaketurnleft.png"));
    private final ImageView imageTail = new ImageView(new Image("resources/views/res/snaketail.png"));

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

    /** {@return the head sprite} */
    public ImageView getImageViewHead() {
        return imageHead;
    }

    /** {@return the straight body sprite} */
    public ImageView getImageViewBody() {
        return imageBody;
    }

    /** {@return the corner sprite} */
    public ImageView getImageViewTurn() {
        return imageTurn;
    }

    /** {@return the head sprite rotation in degrees} */
    public int getSnakeDir() {
        return movement.rotation();
    }

    /** {@return the tail sprite} */
    public ImageView getImageViewTail() {
        return imageTail;
    }
}
