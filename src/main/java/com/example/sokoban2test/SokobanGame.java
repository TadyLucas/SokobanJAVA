package com.example.sokoban2test;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.List;
import java.util.ArrayList;

/**
 * Hlavní třída aplikace Sokoban.
 * Spravuje herní okno a přepínání mezi úrovněmi.
 */
public class SokobanGame extends Application {
    private Stage primaryStage;
    private BorderPane root;
    private TopBar topBar;
    private GameBoard gameBoard;
    private StackPane gameContainer;
    private List<Level> levels;
    private int currentLevelIndex = 0;

    private static final int DEFAULT_WIDTH = 800;
    private static final int DEFAULT_HEIGHT = 600;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        try {
            loadLevels();
            initUI();
            // DON'T call loadLevel() before showing — OR schedule the initial scaling after show
            loadLevel(currentLevelIndex);

            primaryStage.setTitle("Sokoban Game");
            primaryStage.setWidth(DEFAULT_WIDTH);
            primaryStage.setHeight(DEFAULT_HEIGHT);
            primaryStage.centerOnScreen();

            primaryStage.show();

            // initial scale + requestFocus after first layout pass
            javafx.application.Platform.runLater(() -> {
                scaleGameBoard();
                if (gameBoard != null) gameBoard.requestFocus();
            });

            // Add listener to auto-scale game board on window resize
            primaryStage.widthProperty().addListener((obs, oldVal, newVal) -> scaleGameBoard());
            primaryStage.heightProperty().addListener((obs, oldVal, newVal) -> scaleGameBoard());

        } catch (Exception e) {
            showError("Chyba při načítání hry", e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadLevels() throws Exception {
        levels = new ArrayList<>();

        String[] levelFiles = {
                "/levels/level1.xml",
                "/levels/level2.xml",
                "/levels/level3.xml",
                "/levels/level4.xml",
        };

        for (String path : levelFiles) {
            try (InputStream is = getClass().getResourceAsStream(path)) {
                if (is == null) {
                    System.err.println("❌ Nenalezen soubor: " + path);
                    continue;
                }

                Level level = LevelLoader.loadFromStream(is, path);
                levels.add(level);
                System.out.println("✅ Načteno: " + path);
            } catch (Exception e) {
                System.err.println("❌ Chyba při načítání " + path);
                e.printStackTrace();
            }
        }

        if (levels.isEmpty()) {
            throw new Exception("Nebyly nalezeny žádné úrovně!");
        }
    }
    private void initUI() {
        root = new BorderPane();
        topBar = new TopBar(this);
        root.setTop(topBar);

        gameContainer = new StackPane();
        gameContainer.setAlignment(Pos.CENTER);
        gameContainer.setStyle("-fx-background-color: #2c3e50;");

        root.setCenter(gameContainer);

        Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        primaryStage.setScene(scene);
    }

    private void loadLevel(int index) {
        if (index < 0 || index >= levels.size()) return;

        currentLevelIndex = index;
        Level level = levels.get(index);
        level.reset();

        gameBoard = new GameBoard(level, this);
        gameContainer.getChildren().clear();
        gameContainer.getChildren().add(gameBoard.getGameContainer());

        scaleGameBoard(); // scale tiles based on current window size

        gameBoard.requestFocus();
        topBar.updateLevelLabel();
    }

    private void scaleGameBoard() {
        if (gameBoard == null) return;

        double width = primaryStage.getWidth() - 40; // padding
        double height = primaryStage.getHeight() - 100; // top bar + padding
        gameBoard.updateTileSizeBasedOnWindow(width, height);
    }

    public void resizeStage(double scale) {
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double newWidth = screenBounds.getWidth() * scale;
        double newHeight = screenBounds.getHeight() * scale;

        newWidth = Math.max(newWidth, 400);
        newHeight = Math.max(newHeight, 300);

        primaryStage.setWidth(newWidth);
        primaryStage.setHeight(newHeight);
        primaryStage.centerOnScreen();

        scaleGameBoard();
    }

    public void resetLevel() {
        if (currentLevelIndex >= 0 && currentLevelIndex < levels.size()) {
            Level currentLevel = levels.get(currentLevelIndex);
            currentLevel.reset();

            gameBoard = new GameBoard(currentLevel, this);
            gameContainer.getChildren().clear();
            gameContainer.getChildren().add(gameBoard.getGameContainer());

            scaleGameBoard();
            gameBoard.requestFocus();
        }
    }

    public void previousLevel() {
        if (currentLevelIndex > 0) loadLevel(currentLevelIndex - 1);
    }

    public void nextLevel() {
        if (currentLevelIndex < levels.size() - 1) loadLevel(currentLevelIndex + 1);
        else showInfo("Gratulace!", "Dokončili jste všechny úrovně!");
    }

    public void levelComplete() {
        showInfo("Výborně!", "Úroveň " + (currentLevelIndex + 1) + " dokončena!");
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                javafx.application.Platform.runLater(() -> {
                    if (currentLevelIndex < levels.size() - 1) nextLevel();
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public int getCurrentLevelIndex() {
        return currentLevelIndex;
    }

    public int getTotalLevels() {
        return levels.size();
    }

}
