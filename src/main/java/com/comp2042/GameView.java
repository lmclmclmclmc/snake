package com.comp2042;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;

import java.awt.Point;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Displays the active Snake board, its run status, and the controls and scoreboard. */
public class GameView {
    /** Information displayed for each state of a run. */
    enum Status {
        READY("Ready", "Ready to play", "Press an arrow key to start."),
        RUNNING("Playing", "", ""),
        PAUSED("Paused", "Paused", "Press P or choose Resume."),
        LOST("Game over", "Game over", "Press Tab or choose Restart."),
        WON("Level clear", "Level clear", "Press Tab to play again.");

        private final String chip;
        private final String title;
        private final String hint;

        Status(String chip, String title, String hint) {
            this.chip = chip;
            this.title = title;
            this.hint = hint;
        }
    }

    private final Game game;
    private final Level level;
    private final boolean adaptive;
    private final BoardSurface board;
    private final Label statusChip = label("", "status-chip");
    private final Label scoreValue = label("0", "score-value");
    private final Label bestValue = label("0", "stat-value");
    private final Label coinValue = label("0", "stat-value");
    private final ProgressBar coinProgress = new ProgressBar(0);
    private final Label overlayTitle = label("", "overlay-title");
    private final Label overlayHint = label("", "overlay-hint");
    private final StackPane overlay = new StackPane();
    private final Button pause = action("game-pause", "Pause");
    private int bestScore;
    private Status status;

    /**
     * Creates a game view for the selected level and speed option.
     *
     * @param game source of dimensions and scores
     * @param level selected board
     * @param adaptive whether speed scales with coin progress
     * @param bestScore previous personal best
     */
    public GameView(Game game, Level level, boolean adaptive, int bestScore) {
        this.game = game;
        this.level = level;
        this.adaptive = adaptive;
        this.bestScore = bestScore;
        this.board = new BoardSurface(game.getWidth(), game.getHeight());
    }

    /**
     * Builds the board, controls and scoreboard for the game window.
     *
     * @param snake initial snake
     * @param coin initial coin
     * @param obstacles current obstacle field
     * @param togglePause changes between play and pause
     * @param restart starts the same level again
     * @param returnToMenu exits the current run
     * @return the styled JavaFX scene
     */
    public Scene createScene(Snake snake, Coin coin, Obstacle obstacles, Runnable togglePause,
                             Runnable restart, Runnable returnToMenu) {
        Label title = label(level.toString(), "game-title");
        Label dimensions = label(game.getWidth() + " × " + game.getHeight() + " board", "game-subtitle");
        Region headerSpace = new Region();
        HBox.setHgrow(headerSpace, Priority.ALWAYS);
        HBox header = new HBox(14, new VBox(2, title, dimensions), headerSpace,
                label(adaptive ? "Adaptive speed" : "Fixed speed", "mode-chip"), statusChip);
        header.setAlignment(Pos.CENTER_LEFT);
        statusChip.setId("run-status");

        VBox message = new VBox(7, overlayTitle, overlayHint);
        message.getStyleClass().add("overlay-card");
        message.setAlignment(Pos.CENTER);
        message.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        overlay.getStyleClass().add("board-overlay");
        overlay.setId("run-overlay");
        overlay.setMouseTransparent(true);
        overlay.getChildren().add(message);

        StackPane arena = new StackPane(board, overlay);
        arena.getStyleClass().add("board-frame");
        HBox.setHgrow(arena, Priority.ALWAYS);
        VBox sidebar = createSidebar(togglePause, restart, returnToMenu);
        HBox content = new HBox(18, arena, sidebar);

        BorderPane root = new BorderPane(content);
        root.getStyleClass().add("game-scene");
        root.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 18, 0));

        Scene scene = new Scene(root, 880, 602);
        scene.getStylesheets().add(Objects.requireNonNull(
                GameView.class.getResource("/resources/views/game.css")).toExternalForm());
        update(snake, coin, obstacles, Status.READY);
        return scene;
    }

    /**
     * Creates the sidebar and wires its mouse and keyboard-accessible controls.
     *
     * @param togglePause action to pause or resume
     * @param restart action to restart
     * @param returnToMenu action to open the menu
     * @return the styled sidebar
     */
    private VBox createSidebar(Runnable togglePause, Runnable restart, Runnable returnToMenu) {
        scoreValue.setId("scoreLabel");
        bestValue.setId("personal-best");
        coinValue.setId("coin-count");
        coinProgress.setId("coin-progress");
        coinProgress.setMaxWidth(Double.MAX_VALUE);
        coinProgress.setPrefHeight(7);
        coinProgress.setAccessibleText("Coin target progress");

        VBox score = new VBox(4, label("Score", "stat-name"), scoreValue);
        VBox best = new VBox(4, label("Personal best", "stat-name"), bestValue);
        Label coinsCaption = label("Coins", "stat-name");
        coinsCaption.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(coinsCaption, Priority.ALWAYS);
        HBox coins = new HBox(8, coinsCaption, coinValue);
        coins.setAlignment(Pos.CENTER_LEFT);
        VBox progress = new VBox(8, coins, coinProgress);

        pause.getStyleClass().add("pause-action");
        pause.setOnAction(event -> togglePause.run());
        Button restartButton = action("game-restart", "Restart");
        restartButton.setOnAction(event -> restart.run());
        Button menu = action("game-menu", "Back to menu");
        menu.setOnAction(event -> returnToMenu.run());
        VBox actions = new VBox(7, pause, restartButton, menu);
        Label keys = label("Arrow keys to move", "game-keys");

        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);
        VBox sidebar = new VBox(14, score, best, progress, space, actions, keys);
        sidebar.getStyleClass().add("game-sidebar");
        sidebar.setPrefWidth(223);
        sidebar.setMinWidth(223);
        sidebar.setMaxWidth(223);
        return sidebar;
    }

    /**
     * Redraws the board and updates the displayed points, progress, and run status.
     *
     * @param snake current snake
     * @param coin current coin
     * @param obstacles current obstacle field
     * @param status present state of the run
     */
    void update(Snake snake, Coin coin, Obstacle obstacles, Status status) {
        board.update(snake, coin, obstacles, status == Status.WON);
        int score = game.getScorePoints();
        bestScore = Math.max(score, bestScore);
        scoreValue.setText(Integer.toString(score));
        bestValue.setText(Integer.toString(bestScore));
        int target = game.getCoinTarget();
        int collected = game.getCollectedCoins();
        coinValue.setText(collected + " / " + target);
        coinProgress.setProgress(target > 0 ? Math.min(1.0, (double) collected / target) : 0);
        showStatus(status);
    }

    /**
     * Updates the state chip, board message, and pause control.
     *
     * @param next current state to display
     */
    void showStatus(Status next) {
        if (status == next) {
            return;
        }
        status = next;
        statusChip.setText(next.chip);
        overlayTitle.setText(next.title);
        overlayHint.setText(next.hint);
        overlay.setVisible(next != Status.RUNNING);
        overlay.getStyleClass().setAll("board-overlay", "overlay-" + next.name().toLowerCase(Locale.ROOT));
        pause.setText(next == Status.PAUSED ? "Resume" : "Pause");
        pause.setDisable(next != Status.RUNNING && next != Status.PAUSED);
    }

    /** Creates an accessible caption with a game-specific CSS class. */
    private static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    /** Creates a full-width game action button with a stable node identifier. */
    private static Button action(String id, String caption) {
        Button button = new Button(caption);
        button.setId(id);
        button.getStyleClass().add("game-action");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    /** Maintains square tiles as the available canvas area changes. */
    private static final class BoardSurface extends Pane {
        private static final Color TILE = Color.web("#172c24");
        private static final Color TILE_ALT = Color.web("#1a3128");
        private static final Color GRID = Color.web("#314b40");
        private static final Color WALL_EDGE = Color.web("#78908b");
        private static final Color WALL_FACE = Color.web("#46635e");
        private static final Color JADE_SPINE = Color.web("#35876f");
        private static final Color JADE_SHADOW = Color.web("#143b34");
        private static final Color JADE_BODY = Color.web("#55bf93");
        private static final Color JADE_BODY_ALT = Color.web("#4cae87");
        private static final Color JADE_HIGHLIGHT = Color.web("#9aefb6");
        private static final Color JADE_FACE = Color.web("#7be1a5");
        private static final Color BRASS = Color.web("#ffd180");
        private static final Color BRASS_SHADE = Color.web("#c18e53");
        private static final Color EYE = Color.web("#112d26");
        private static final Color PEARL = Color.web("#f5f6c8");
        private static final Color HIT_FACE = Color.web("#edaa70");

        private final int columns;
        private final int rows;
        private final Canvas canvas = new Canvas();
        private Snake snake;
        private Coin coin;
        private Obstacle obstacles;
        private boolean won;
        private double cell;

        BoardSurface(int columns, int rows) {
            this.columns = columns;
            this.rows = rows;
            canvas.setId("live-board");
            canvas.setManaged(false);
            getChildren().add(canvas);
            setMinSize(240, 220);
            setPrefSize(500, 440);
        }

        /** Updates the board references and redraws the current position. */
        void update(Snake snake, Coin coin, Obstacle obstacles, boolean won) {
            this.snake = snake;
            this.coin = coin;
            this.obstacles = obstacles;
            this.won = won;
            draw();
        }

        /** Centers the canvas and chooses a cell size that fits the pane. */
        @Override
        protected void layoutChildren() {
            cell = Math.max(1, Math.floor(Math.min((getWidth() - 24) / columns, (getHeight() - 24) / rows)));
            double width = cell * columns;
            double height = cell * rows;
            canvas.setWidth(width);
            canvas.setHeight(height);
            canvas.relocate(Math.floor((getWidth() - width) / 2), Math.floor((getHeight() - height) / 2));
            draw();
        }

        /** Paints the grid, obstacles, coin, and snake in that order. */
        private void draw() {
            if (snake == null || cell == 0) {
                return;
            }
            GraphicsContext g = canvas.getGraphicsContext2D();
            g.setFill(TILE);
            g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
            g.setFill(TILE_ALT);
            for (int y = 0; y < rows; y++) {
                for (int x = y % 2; x < columns; x += 2) {
                    g.fillRect(x * cell, y * cell, cell, cell);
                }
            }
            g.setStroke(GRID);
            g.setLineWidth(1);
            g.strokeRect(0.5, 0.5, canvas.getWidth() - 1, canvas.getHeight() - 1);

            for (Point point : obstacles.getObstacles()) {
                drawWall(g, point);
            }
            if (!won) {
                drawCoin(g, coin);
            }
            drawSnake(g, snake);
        }

        /** Draws a raised wall tile that contrasts with the coin and snake. */
        private void drawWall(GraphicsContext g, Point point) {
            double x = point.x * cell;
            double y = point.y * cell;
            double inset = cell * 0.12;
            double size = cell - 2 * inset;
            g.setFill(WALL_FACE);
            g.fillRoundRect(x + inset, y + inset, size, size, cell * 0.23, cell * 0.23);
            g.setStroke(WALL_EDGE);
            g.setLineWidth(Math.max(1, cell * 0.05));
            g.strokeRoundRect(x + inset, y + inset, size, size, cell * 0.23, cell * 0.23);
            g.strokeLine(x + cell * 0.29, y + cell * 0.65, x + cell * 0.71, y + cell * 0.65);
        }

        /** Draws a token using the visual accent for its coin type. */
        private void drawCoin(GraphicsContext g, Coin coin) {
            Point point = coin.getPos();
            double x = (point.x + 0.5) * cell;
            double y = (point.y + 0.5) * cell;
            double radius = cell * 0.34;
            Color accent = coinAccent(coin);
            g.setFill(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0.20));
            g.fillOval(x - cell * 0.46, y - cell * 0.46, cell * 0.92, cell * 0.92);
            g.setFill(accent);
            g.fillPolygon(new double[]{x, x + radius, x, x - radius},
                    new double[]{y - radius, y, y + radius, y}, 4);
            g.setFill(Color.web("#fff3db"));
            g.fillOval(x - cell * 0.085, y - cell * 0.15, cell * 0.15, cell * 0.15);
        }

        /** Returns the accent used for a particular coin's token. */
        private static Color coinAccent(Coin coin) {
            if (coin instanceof BlueCoin) {
                return Color.web("#86d9ff");
            }
            if (coin instanceof SilverCoin) {
                return Color.web("#d5e2e7");
            }
            if (coin instanceof RainbowCoin) {
                return Color.web("#ee9bef");
            }
            if (coin instanceof GoldCoin) {
                return Color.web("#fff09a");
            }
            return Color.web("#ffc365");
        }

        /** Draws the jade dragon along the occupied cells, facing the current heading. */
        private void drawSnake(GraphicsContext g, Snake snake) {
            List<Point> body = snake.getBody();
            Point head = snake.getHead();
            g.save();
            g.setLineCap(StrokeLineCap.ROUND);
            g.setStroke(JADE_SPINE);
            g.setLineWidth(cell * 0.36);
            for (int i = 0; i < body.size(); i++) {
                Point from = body.get(i);
                Point to = i + 1 < body.size() ? body.get(i + 1) : head;
                connectScales(g, from, to);
            }
            for (int i = 0; i < body.size(); i++) {
                Point from = body.get(i);
                Point next = i + 1 < body.size() ? body.get(i + 1) : head;
                drawScale(g, from, next, i);
            }
            drawDragonHead(g, head, snake.getHeadingRotation() - 90, snake.getDead());
            g.restore();
        }

        /**
         * Draws a link between scales, ending links at the border when the snake wraps.
         *
         * @param g current board graphics
         * @param from first occupied cell
         * @param to next occupied cell toward the head
         */
        private void connectScales(GraphicsContext g, Point from, Point to) {
            int dx = to.x - from.x;
            int dy = to.y - from.y;
            double x = center(from.x);
            double y = center(from.y);
            double nextX = center(to.x);
            double nextY = center(to.y);
            if (Math.abs(dx) + Math.abs(dy) == 1) {
                g.strokeLine(x, y, nextX, nextY);
            } else {
                double edgeX = wrappedStep(dx) * cell / 2;
                double edgeY = wrappedStep(dy) * cell / 2;
                g.strokeLine(x, y, x + edgeX, y + edgeY);
                g.strokeLine(nextX - edgeX, nextY - edgeY, nextX, nextY);
            }
        }

        /**
         * Paints a faceted jade scale or the gold-tipped tail in one board cell.
         *
         * @param g current board graphics
         * @param point occupied cell
         * @param next next occupied cell toward the head
         * @param index segment index from the tail
         */
        private void drawScale(GraphicsContext g, Point point, Point next, int index) {
            int dx = wrappedStep(next.x - point.x);
            int dy = wrappedStep(next.y - point.y);
            g.save();
            g.translate(center(point.x), center(point.y));
            g.rotate(Math.toDegrees(Math.atan2(dy, dx)));
            g.scale(cell, cell);
            if (index == 0) {
                facet(g, JADE_SHADOW, -0.47, 0, -0.13, -0.35, 0.36, -0.17, 0.43, 0,
                        0.36, 0.17, -0.13, 0.35);
                facet(g, JADE_BODY, -0.43, 0, -0.12, -0.28, 0.34, -0.11, 0.40, 0,
                        0.34, 0.11, -0.12, 0.28);
                facet(g, BRASS, -0.45, 0, -0.12, -0.28, -0.21, -0.02, -0.12, 0.28);
            } else {
                facet(g, JADE_SHADOW, -0.40, 0, -0.24, -0.34, 0.20, -0.34, 0.43, 0,
                        0.20, 0.34, -0.24, 0.34);
                facet(g, index % 2 == 0 ? JADE_BODY : JADE_BODY_ALT, -0.35, 0, -0.21, -0.28,
                        0.19, -0.28, 0.37, 0, 0.19, 0.28, -0.21, 0.28);
                facet(g, JADE_HIGHLIGHT, -0.30, 0, -0.18, -0.25, 0.17, -0.25, 0.28, -0.06,
                        0.07, -0.11);
                if (index % 3 == 0) {
                    facet(g, BRASS, -0.11, 0, 0.02, -0.10, 0.17, 0, 0.02, 0.10);
                }
            }
            g.restore();
        }

        /**
         * Draws the horned dragon head and rotates it to the movement direction.
         *
         * @param g current board graphics
         * @param head the occupied head cell
         * @param angle facing angle, with zero pointing right
         * @param hit whether to use the collision accent
         */
        private void drawDragonHead(GraphicsContext g, Point head, double angle, boolean hit) {
            g.save();
            g.translate(center(head.x), center(head.y));
            g.rotate(angle);
            g.scale(cell, cell);

            // The rear horns and the tapered snout keep the silhouette recognizable at game scale.
            facet(g, BRASS_SHADE, -0.46, -0.46, -0.13, -0.35, 0.00, -0.15, -0.32, -0.21);
            facet(g, BRASS_SHADE, -0.46, 0.46, -0.13, 0.35, 0.00, 0.15, -0.32, 0.21);
            facet(g, BRASS, -0.43, -0.45, -0.17, -0.33, -0.03, -0.19, -0.27, -0.23);
            facet(g, BRASS, -0.43, 0.45, -0.17, 0.33, -0.03, 0.19, -0.27, 0.23);
            facet(g, JADE_SHADOW, -0.32, 0, -0.27, -0.33, 0.12, -0.36, 0.43, -0.19,
                    0.48, 0, 0.43, 0.19, 0.12, 0.36, -0.27, 0.33);
            facet(g, hit ? HIT_FACE : JADE_FACE, -0.29, 0, -0.22, -0.28, 0.10, -0.30,
                    0.39, -0.15, 0.44, 0, 0.39, 0.15, 0.10, 0.30, -0.22, 0.28);
            facet(g, hit ? BRASS : JADE_HIGHLIGHT, -0.19, 0, -0.05, -0.14, 0.28, -0.11,
                    0.40, 0, 0.28, 0.11, -0.05, 0.14);

            facet(g, EYE, -0.04, -0.26, 0.18, -0.21, 0.09, -0.12, -0.04, -0.16);
            facet(g, EYE, -0.04, 0.26, 0.18, 0.21, 0.09, 0.12, -0.04, 0.16);
            g.setFill(PEARL);
            g.fillOval(0.045, -0.210, 0.068, 0.068);
            g.fillOval(0.045, 0.142, 0.068, 0.068);
            g.restore();
        }

        /**
         * Fills a closed facet from successive coordinate pairs in cell units.
         *
         * @param g current board graphics
         * @param color fill color
         * @param points alternating x and y coordinates
         */
        private static void facet(GraphicsContext g, Color color, double... points) {
            g.beginPath();
            g.moveTo(points[0], points[1]);
            for (int i = 2; i < points.length; i += 2) {
                g.lineTo(points[i], points[i + 1]);
            }
            g.closePath();
            g.setFill(color);
            g.fill();
        }

        /** {@return an axis step corrected for crossing the board edge} */
        private static int wrappedStep(int delta) {
            return Math.abs(delta) > 1 ? -Integer.signum(delta) : delta;
        }

        /** {@return the pixel coordinate of a cell center on either axis} */
        private double center(int coordinate) {
            return (coordinate + 0.5) * cell;
        }
    }
}
