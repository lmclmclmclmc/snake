package com.comp2042;

/** A collectible that creates obstacles on an empty obstacle field. */
public class SilverCoin extends Coin {
    /**
     * Places this power-up on an available cell.
     *
     * @param x number of columns
     * @param y number of rows
     * @param snek current snake
     * @param obstacle obstacle field
     */
    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }


    /** {@inheritDoc} */
    public int getPoints() {
        int points = 5;
        return points;
    }
}
