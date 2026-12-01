package com.comp2042;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

/** Connects menu choices to run creation and high scores. */
public class MainMenuController {

    @FXML
    private VBox levelCards;
    @FXML
    private Label levelDescription;
    @FXML
    private Canvas heroBoard;
    @FXML
    private CheckBox adaptiveSpeed;
    @FXML
    private Button btn_start;

    private final ToggleGroup selection = new ToggleGroup();
    private final Map<Level, Label> scoreValues = new EnumMap<>(Level.class);
    private final Map<Level, ToggleButton> levelButtons = new EnumMap<>(Level.class);

    private final ViewManager viewManager = Main.getViewManager();
    private final HighScores scores = new HighScores(
            Path.of(System.getProperty("user.home"), ".comp2042-snake", "scores.properties"));

    /** Draws the cover art, builds the level cards, and selects Classic. */
    @FXML
    private void initialize() {
        Artwork.drawCover(heroBoard);
        for (Level level : Level.values()) {
            ToggleButton card = createLevelCard(level);
            levelButtons.put(level, card);
            levelCards.getChildren().add(card);
        }
        selection.selectedToggleProperty().addListener((observable, previous, selected) -> {
            if (selected == null) {
                selection.selectToggle(previous);
                return;
            }
            Level level = (Level) selected.getUserData();
            levelDescription.setText(level.description());
            btn_start.setText("Play " + level);
        });
        selection.selectToggle(levelButtons.get(Level.CLASSIC));
        refreshRecords();
    }

    /**
     * Builds the selectable row and its map preview.
     *
     * @param level board represented by the row
     * @return the level's card toggle
     */
    private ToggleButton createLevelCard(Level level) {
        ToggleButton card = new ToggleButton();
        card.setId("level-" + level.name());
        card.setToggleGroup(selection);
        card.setUserData(level);
        card.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("level-card");

        Canvas preview = new Canvas(57, 42);
        Artwork.drawMap(preview, level);
        VBox details = new VBox(3, label(level.toString(), "level-name"),
                label(level.width() + " × " + level.height() + " board", "level-dimensions"));
        HBox.setHgrow(details, Priority.ALWAYS);

        Label best = label("", "level-record");
        scoreValues.put(level, best);
        VBox record = new VBox(2, label("BEST", "level-record-label"), best);
        record.setAlignment(Pos.CENTER_RIGHT);

        HBox content = new HBox(13, preview, details, record);
        content.setAlignment(Pos.CENTER_LEFT);
        content.prefWidthProperty().bind(Bindings.max(0, card.widthProperty().subtract(34)));
        content.setMouseTransparent(true);
        card.setGraphic(content);
        return card;
    }

    /**
     * Creates a label styled for the menu.
     *
     * @param text text to display
     * @param style CSS style class to apply
     * @return the styled label
     */
    private static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    /** Updates visible and accessible records after a run. */
    private void refreshRecords() {
        for (Level level : Level.values()) {
            int score = scores.best(level);
            scoreValues.get(level).setText(Integer.toString(score));
            levelButtons.get(level).setAccessibleText(level + ". Personal best: " + score);
        }
    }

    /** Opens the selected level and hides the main menu. */
    public void handleStart() {
        Toggle selected = selection.getSelectedToggle();
        if (selected == null) {
            return;
        }
        Level level = (Level) selected.getUserData();
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        boolean adaptive = adaptiveSpeed.isSelected();
        gameStage.setTitle("Snake Game | " + level + (adaptive ? " | Adaptive speed" : ""));
        gameStage.setScene(createGameScene(gameStage, level, adaptive));
        gameStage.show();
        viewManager.getPrimaryStage().hide();
    }

    /**
     * Creates run state, prepares the scene, and attaches input handlers.
     *
     * @param gameStage target window
     * @param level selected layout and objective
     * @param adaptive whether the pace increases with progress
     * @return the game scene for the selected level
     */
    private Scene createGameScene(Stage gameStage, Level level, boolean adaptive) {
        Game game = new Game(level, adaptive);
        Obstacle obstacle = new Obstacle(level);
        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        GameView gameView = new GameView(game, level, adaptive, scores.best(level));
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage, () -> {
            refreshRecords();
            viewManager.getPrimaryStage().show();
            gameStage.close();
        }, points -> scores.record(level, points));
        gameStage.setOnHidden(event -> controller.finishRun());

        Scene gameScene = gameView.createScene(snek, coin, obstacle, controller::togglePause,
                controller::restart, controller::exitToMenu);
        gameScene.addEventFilter(KeyEvent.KEY_PRESSED, controller::handle);
        return gameScene;
    }

    /** Draws the arcade illustration and the level map thumbnails. */
    private static final class Artwork {
        /** Paints the main illustration onto its decorative canvas. */
        private static void drawCover(Canvas canvas) {
            GraphicsContext g = canvas.getGraphicsContext2D();
            g.setFill(Color.web("#10221c"));
            g.fillRoundRect(0, 0, canvas.getWidth(), canvas.getHeight(), 22, 22);
            g.setStroke(Color.web("#537065"));
            g.strokeRoundRect(0.5, 0.5, canvas.getWidth() - 1, canvas.getHeight() - 1, 22, 22);
            int columns = 14;
            int rows = 10;
            int cell = 22;
            int x = 21;
            int y = 28;
            g.setFill(Color.web("#182e26"));
            g.fillRoundRect(x - 3, y - 3, columns * cell + 6, rows * cell + 6, 10, 10);
            g.setStroke(Color.web("#294337"));
            for (int column = 0; column <= columns; column++) {
                g.strokeLine(x + column * cell, y, x + column * cell, y + rows * cell);
            }
            for (int row = 0; row <= rows; row++) {
                g.strokeLine(x, y + row * cell, x + columns * cell, y + row * cell);
            }

            int[] snakeColumns = {1, 4, 4, 8, 8, 11};
            int[] snakeRows = {7, 7, 4, 4, 2, 2};
            double[] sx = new double[snakeColumns.length];
            double[] sy = new double[snakeRows.length];
            for (int i = 0; i < sx.length; i++) {
                sx[i] = x + (snakeColumns[i] + 0.5) * cell;
                sy[i] = y + (snakeRows[i] + 0.5) * cell;
            }
            g.setLineCap(StrokeLineCap.ROUND);
            g.setLineJoin(StrokeLineJoin.ROUND);
            g.setStroke(Color.web("#101e16"));
            g.setLineWidth(23);
            g.strokePolyline(sx, sy, sx.length);
            g.setStroke(Color.web("#84b957"));
            g.setLineWidth(16);
            g.strokePolyline(sx, sy, sx.length);
            g.setStroke(Color.web("#a8dc78"));
            g.setLineWidth(2);
            g.strokePolyline(sx, sy, sx.length);

            double hx = sx[sx.length - 1];
            double hy = sy[sy.length - 1];
            g.setFill(Color.web("#c8f481"));
            g.fillRoundRect(hx - 9, hy - 10, 22, 20, 8, 8);
            g.setFill(Color.web("#1b3424"));
            g.fillOval(hx + 4, hy - 6, 3.5, 3.5);
            g.fillOval(hx + 4, hy + 2, 3.5, 3.5);

            double cx = x + 12.5 * cell;
            double cy = y + 6.5 * cell;
            g.setFill(Color.web("#906a2c", 0.30));
            g.fillOval(cx - 15, cy - 15, 30, 30);
            g.setFill(Color.web("#ffc868"));
            g.fillPolygon(new double[]{cx, cx + 10, cx, cx - 10},
                    new double[]{cy - 12, cy, cy + 12, cy}, 4);
            g.setFill(Color.web("#fff0b6"));
            g.fillOval(cx - 3, cy - 5, 4, 5);
        }

        /** Draws the fixed walls of a level in a small card thumbnail. */
        private static void drawMap(Canvas canvas, Level level) {
            GraphicsContext g = canvas.getGraphicsContext2D();
            double width = canvas.getWidth();
            double height = canvas.getHeight();
            g.setFill(Color.web("#223b30"));
            g.fillRoundRect(0, 0, width, height, 13, 13);
            double cell = Math.min((width - 12) / level.width(), (height - 10) / level.height());
            double x = (width - level.width() * cell) / 2;
            double y = (height - level.height() * cell) / 2;
            g.setFill(Color.web("#335243"));
            g.fillRect(x, y, level.width() * cell, level.height() * cell);
            g.setFill(switch (level) {
                case CLASSIC -> Color.web("#b9e386");
                case ORCHARD -> Color.web("#edc278");
                case MAZE -> Color.web("#abd4e2");
            });
            for (Level.Wall wall : level.walls()) {
                g.fillRect(x + wall.x() * cell, y + wall.y() * cell, cell + 0.15, cell + 0.15);
            }
            g.fillOval(x + (level.width() / 2.0 - 0.65) * cell,
                    y + (level.height() / 2.0 - 0.65) * cell, 1.3 * cell, 1.3 * cell);
        }
    }
}
