package com.comp2042;

import javafx.scene.image.Image;

/** A collectible that temporarily increases the movement rate. */
public class RainbowCoin extends Coin {
    private Image image = new Image("resources/views/res/rainbowcoin.png");

    /**
     * Places this power-up on an available cell.
     *
     * @param x number of columns
     * @param y number of rows
     * @param snek current snake
     * @param obstacle obstacle field
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    /** {@inheritDoc} */
    public int getPoints() {
        int points = 5;
        return points;
    }

    /** {@return the extra moves per second granted by a Rainbow coin} */
    public double getSpeedBonus() {
        double speedBonus = 5;
        return speedBonus;
    }

    /** {@inheritDoc} */
    public Image getImage() {
        return image;
    }
}
