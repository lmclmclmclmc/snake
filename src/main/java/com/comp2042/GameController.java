package com.comp2042;

import com.comp2042.GameView.Status;
import com.comp2042.SnakeMovement.Direction;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;
import java.util.function.IntConsumer;

/** Coordinates the JavaFX clock, player input, and game state. */
public class GameController {
    private Snake snek;
    private Coin coin;
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;
    private final Runnable returnToMenu;
    private final IntConsumer recordScore;
    private final CoinFactory coinFactory = new CoinFactory();
    private final Steering steering = new Steering();
    private final Timeline animation = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> tick()));

    /**
     * Creates the controller and configures its initial game clock.
     *
     * @param snek starting snake
     * @param coin initial coin
     * @param game run state and settings
     * @param gameView board and score display
     * @param obstacle obstacle field
     * @param stage game window
     * @param returnToMenu action that opens the menu
     * @param recordScore callback that receives run points
     */
    public GameController(Snake snek, Coin coin, Game game, GameView gameView,
                          Obstacle obstacle, Stage stage, Runnable returnToMenu, IntConsumer recordScore) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;
        this.returnToMenu = returnToMenu;
        this.recordScore = recordScore;
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.tickRate(0));
    }

    /** Advances the snake, handles coin collection, and refreshes the view. */
    private void tick() {
        if (hasEnded()) {
            finishRun();
            return;
        }

        KeyCode direction = steering.advance();
        Direction movement = switch (direction) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> throw new IllegalStateException("Expected an arrow direction");
        };

        if (snek.advance(movement, coin)) {
            collectCoin();
            if (!game.gameWon()) {
                newCoin();
            }
        }

        refreshView();
        if (hasEnded()) {
            finishRun();
        }
    }

    /**
     * Handles steering, pause, restart, fullscreen, and menu keys.
     *
     * @param event key event from the game scene
     */
    public void handle(KeyEvent event) {
        KeyCode code = event.getCode();
        if (code.isArrowKey()) {
            if (!hasEnded()) {
                steering.requestTurn(code);
                animation.play();
                gameView.showStatus(status());
            }
            event.consume();
            return;
        }

        switch (code) {
            case P -> togglePause();
            case TAB -> restart();
            case ESCAPE -> exitToMenu();
            case PLUS, ADD -> stage.setFullScreen(true);
            case MINUS, SUBTRACT -> stage.setFullScreen(false);
            case EQUALS -> {
                if (!event.isShiftDown()) {
                    return;
                }
                stage.setFullScreen(true);
            }
            default -> {
                return;
            }
        }
        event.consume();
    }

    /** Switches between playing and paused when a run has started. */
    void togglePause() {
        if (hasEnded()) {
            return;
        }
        switch (animation.getStatus()) {
            case RUNNING -> animation.pause();
            case PAUSED -> animation.play();
            case STOPPED -> { }
        }
        gameView.showStatus(status());
    }

    /** Records the current run and displays the menu. */
    void exitToMenu() {
        finishRun();
        returnToMenu.run();
    }

    /** Stops the clock and records the score before switching away from the run. */
    public void finishRun() {
        animation.stop();
        recordScore.accept(game.getScorePoints());
    }

    /** {@return whether the snake has died or reached the coin target} */
    private boolean hasEnded() {
        return snek.getDead() || game.gameWon();
    }

    /** Records the current score and restores the selected level's initial state. */
    void restart() {
        finishRun();
        obstacle.reset();
        game.resetScore();
        steering.reset();
        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        animation.setRate(game.tickRate(0));
        refreshView();
    }

    /** Redraws the board and updates points, progress, and outcome labels. */
    private void refreshView() {
        gameView.update(snek, coin, obstacle, status());
    }

    /** {@return the display state derived from the game and its clock} */
    private Status status() {
        if (game.gameWon()) {
            return Status.WON;
        }
        if (snek.getDead()) {
            return Status.LOST;
        }
        return switch (animation.getStatus()) {
            case RUNNING -> Status.RUNNING;
            case PAUSED -> Status.PAUSED;
            case STOPPED -> Status.READY;
        };
    }

    /** Applies points, progress, power-up effects, and the resulting movement pace. */
    private void collectCoin() {
        snek.ignoreBorders(coin instanceof BlueCoin);
        if (coin instanceof SilverCoin) {
            int obstacleCount = new Random().nextInt(game.getWidth() * game.getHeight() / 20) + 3;
            obstacle.newObstacles(snek, coin, obstacleCount);
            game.setObstacleCount(obstacle.getObstacles().size());
        }
        game.addPoints(coin.getPoints());
        game.incScore();
        double coinBoost = coin instanceof RainbowCoin rainbow ? rainbow.getSpeedBonus() : 0;
        animation.setRate(game.tickRate(coinBoost));
    }

    /** Places the next coin using the coin factory. */
    private void newCoin() {
        coin = coinFactory.create(game, snek, obstacle);
    }
}
