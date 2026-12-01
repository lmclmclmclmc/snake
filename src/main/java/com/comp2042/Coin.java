package com.comp2042;

import javafx.scene.image.Image;

import java.awt.*;
import java.util.Random;

/** A standard collectible with a board position, point value, and sprite. */
public class Coin {
    private Point pos;
    private Image image = new Image("resources/views/res/redcoin.png");

    /**
     * Places a coin on a free board cell.
     *
     * @param x number of columns
     * @param y number of rows
     * @param snek snake whose cells are occupied
     * @param obstacle obstacle field
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        int tx;
        int ty;
        do {
            Random rnd = new Random();

            tx = rnd.nextInt(x);
            ty = rnd.nextInt(y);
            pos = new Point(tx, ty);
        } while (snek.occupies(pos) || obstacle.getObstacles().contains(pos));
    }

    /** {@return a copy of the coin's grid position} */
    public Point getPos() {
        return new Point(pos);
    }

    /** {@return the points awarded for collecting this coin} */
    public int getPoints() {
        int points = 5;
        return points;
    }

    /** {@return the sprite displayed for this coin} */
    public Image getImage() {
        return image;
    }
}
