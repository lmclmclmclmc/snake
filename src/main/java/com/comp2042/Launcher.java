package com.comp2042;

/** Entry point for the packaged JAR, where JavaFX is loaded from the classpath. */
public final class Launcher {
    private Launcher() {
    }

    /**
     * Starts the JavaFX game from its packaged JAR.
     *
     * @param args command-line arguments forwarded to JavaFX
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
