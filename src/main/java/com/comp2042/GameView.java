package com.comp2042;

import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.Point;
import java.util.Arrays;
import java.util.List;

/** Renders the board, sprites, scores, and run outcome. */
public class GameView {

    /** Canvas attached to the game scene. */
    public Canvas gridCanvas;
    private GraphicsContext gc;

    /** Indicator shown when a collision ends the game. */
    public Label gameOverLabel;
    /** Indicator shown when the coin target is reached. */
    public Label gameWonLabel;
    /** Displays points, the personal best, and coin progress. */
    public Label scoreLabel;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;
    private int bestScore;

    private final Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private final int[][] turnArray;

    /**
     * Creates a view with the level's starting record.
     *
     * @param game state and dimensions to display
     * @param bestScore saved best for the selected level
     */
    public GameView(Game game, int bestScore) {
        this.game = game;
        this.bestScore = bestScore;
        this.turnArray = new int[game.getWidth()][game.getHeight()];
    }

    /**
     * Initializes the board canvas and game labels.
     *
     * @param scene scene providing the board dimensions
     * @param snek snake to draw
     * @param coin initial coin
     * @param obstacle obstacle field
     */
    public void makeScene(Scene scene, Snake snek, Coin coin, Obstacle obstacle) {
        Scene gameScene = scene;
        gridCanvas = new Canvas(gameScene.getWidth(), gameScene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snek, obstacle);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label();
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setVisible(true);
        updateScoreLabel();
    }

    /**
     * Switches screen mode and redraws the board.
     *
     * @param fullScreen whether to enable fullscreen
     * @param primaryStage game window
     * @param obstacle obstacle field
     * @param snek snake to draw
     * @param coin coin to draw
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double xScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double yScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            if (xScaling < yScaling) {
                fullScale = xScaling;
            } else {
                fullScale = yScaling;
            }
            gridCanvas.setWidth(gridCanvas.getWidth() * fullScale);
            gridCanvas.setHeight(gridCanvas.getHeight() * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        drawGrid(coin, snek, obstacle);
    }

    /**
     * Paints the background and current board contents.
     *
     * @param coin visible coin
     * @param snek snake to render
     * @param obstacle obstacle field to render
     */
    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle) {
        gc.setFill(game.getColor());
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(coin.getImage(), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        List<Point> body = snek.getBody();
        for (int index = 0; index < body.size(); index++) {
            drawBody(snek, body, index);
        }
        Point tail = body.get(0);
        turnArray[tail.x][tail.y] = 0;
        drawHead(snek);

        gc.setFill(obstacle.getColor());
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(point.x * game.getMultiplier() * fullScale, point.y * game.getMultiplier() * fullScale, game.getMultiplier() * fullScale, game.getMultiplier() * fullScale);
        }
    }

    /**
     * Draws the head at its current position and heading.
     *
     * @param snek snake to render
     */
    private void drawHead(Snake snek) {
        drawSprite(snek.getImageViewHead(), snek.getHead(), snek.getSnakeDir());
    }

    /**
     * Draws one body segment from a snapshot of the snake.
     *
     * @param snek source of the sprite images
     * @param body positions ordered from tail to neck
     * @param index segment index
     */
    private void drawBody(Snake snek, List<Point> body, int index) {
        Point point = body.get(index);
        int turn = turnArray[point.x][point.y];
        if (body.size() == 1) {
            drawSprite(snek.getImageViewTail(), point, snek.getSnakeDir());
        } else if (index == 0) {
            drawSprite(snek.getImageViewTail(), point, tailRotation(point, body.get(1)));
        } else if (turn != 0) {
            drawSprite(snek.getImageViewTurn(), point, 90 * turn);
        } else {
            int rotation = point.y == body.get(index - 1).y ? 270 : 0;
            drawSprite(snek.getImageViewBody(), point, rotation);
        }
    }

    /**
     * Finds the direction from the tail to the adjacent segment after wrapping.
     *
     * @param tail tail cell
     * @param adjacent adjacent body cell
     * @return rotation in degrees
     */
    private int tailRotation(Point tail, Point adjacent) {
        if (tail.x == adjacent.x) {
            return Math.floorMod(adjacent.y - tail.y, game.getHeight()) == 1 ? 180 : 0;
        }
        return Math.floorMod(adjacent.x - tail.x, game.getWidth()) == 1 ? 90 : 270;
    }

    /**
     * Rotates and paints a sprite at a grid cell.
     *
     * @param sprite image view to draw
     * @param point grid coordinates
     * @param rotation rotation in degrees
     */
    private void drawSprite(ImageView sprite, Point point, int rotation) {
        sprite.setRotate(rotation);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = sprite.snapshot(params, null);
        double cellSize = game.getMultiplier() * fullScale;
        double spriteSize = cellSize * fullScale;
        gc.drawImage(rotatedImage, point.x * cellSize, point.y * cellSize, spriteSize, spriteSize);
    }

    /**
     * Records a corner for the cell the head is leaving.
     *
     * @param head current head position
     * @param previous old direction
     * @param direction new direction
     */
    public void recordTurn(Point head, KeyCode previous, KeyCode direction) {
        turnArray[head.x][head.y] = switch (previous) {
            case LEFT -> direction == KeyCode.UP ? 2 : 3;
            case DOWN -> direction == KeyCode.RIGHT ? 2 : 1;
            case RIGHT -> direction == KeyCode.UP ? 1 : 4;
            case UP -> direction == KeyCode.RIGHT ? 3 : 4;
            default -> throw new IllegalArgumentException("Expected an arrow direction");
        };
    }

    /** Clears sprite turn markers from the previous run. */
    public void clearTurns() {
        for (int[] column : turnArray) {
            Arrays.fill(column, 0);
        }
    }

    /**
     * Shows or hides the collision outcome label.
     *
     * @param snek snake whose status is displayed
     */
    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    /** Shows or hides the win label according to the current objective. */
    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    /** Refreshes the current points, best score, and coin counter. */
    public void updateScoreLabel() {
        int score = game.getScorePoints();
        bestScore = Math.max(bestScore, score);
        scoreLabel.setText("Score " + score + "  Best " + bestScore + "  "
                + game.getCollectedCoins() + "/" + game.getCoinTarget() + " coins");
    }

}
