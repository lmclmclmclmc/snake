package com.comp2042;

import javafx.scene.input.KeyCode;

/** Holds the movement direction and one pending turn for a single game. */
final class Steering {
    private KeyCode heading = KeyCode.LEFT;
    private KeyCode pending;

    /** {@return the active movement direction before applying any pending turn} */
    KeyCode heading() {
        return heading;
    }

    /**
     * Queues the first valid turn for the next tick.
     *
     * @param direction requested direction
     */
    void requestTurn(KeyCode direction) {
        if (pending == null && direction != heading && DirectionValidator.canTurn(heading, direction)) {
            pending = direction;
        }
    }

    /**
     * Applies and clears the pending turn.
     *
     * @return the movement key for this tick
     */
    KeyCode advance() {
        if (pending != null) {
            heading = pending;
            pending = null;
        }
        return heading;
    }

    /** Clears pending input and restores the starting direction. */
    void reset() {
        heading = KeyCode.LEFT;
        pending = null;
    }
}
