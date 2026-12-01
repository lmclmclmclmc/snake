package com.comp2042;

import javafx.scene.image.Image;

/** A collectible worth more than the standard coin. */
public class GoldCoin extends Coin {
    private Image image = new Image("resources/views/res/goldcoin.png");

    /**
     * Places this power-up on an available cell.
     *
     * @param x number of columns
     * @param y number of rows
     * @param snek current snake
     * @param obstacle obstacle field
     */
    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /** {@inheritDoc} */
    public Image getImage() {
        return image;
    }

    /** {@inheritDoc} */
    public int getPoints() {
        int points = 15;
        return points;
    }
}
