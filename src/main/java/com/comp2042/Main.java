package com.comp2042;

import javafx.application.Application;
import javafx.stage.Stage;

/** Starts the JavaFX application and provides access to its view manager. */
public class Main extends Application {

    private static ViewManager viewManager;

    /**
     * Creates the window manager and opens the menu.
     *
     * @param primaryStage stage supplied by JavaFX at startup
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initalizeMainMenu();
    }

    /**
     * Starts the JavaFX lifecycle.
     *
     * @param args arguments forwarded to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }

    /** {@return the shared view manager after startup} */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
