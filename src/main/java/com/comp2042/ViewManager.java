package com.comp2042;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

/** Creates the menu and game windows and loads the menu FXML. */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private Stage gameStage;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /** Creates the manager for the application's stages. */
    public ViewManager() {
    }

    /** Loads the menu scene and shows the main window. */
    public void initalizeMainMenu() {
        Parent root;
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not open the Snake menu.", exception);
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /** {@return the main menu window} */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /** Creates a window for the selected level. */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

    /** {@return the current game window or null before a game opens} */
    public Stage getGameStage() {
        return gameStage;
    }
}
