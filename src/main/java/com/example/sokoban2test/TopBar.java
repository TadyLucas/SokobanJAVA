package com.example.sokoban2test;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.Screen;

/**
 * Horní ovládací panel aplikace.
 * Obsahuje tlačítka pro změnu velikosti, navigaci a reset.
 */
public class TopBar extends HBox {
    private Button size100;
    private Button size75;
    private Button size50;
    private Label levelLabel;
    private Button prevLevel;
    private Button reset;
    private Button nextLevel;

    private SokobanGame game;

    /**
     * Konstruktor horního panelu.
     *
     * @param game Reference na hlavní hru
     */
    public TopBar(SokobanGame game) {
        this.game = game;
        init();
    }

    /**
     * Inicializuje komponenty panelu.
     */
    private void init() {
        // Nastavení vzhledu panelu
        setPadding(new Insets(10));
        setSpacing(20);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #ccc; -fx-border-width: 0 0 1 0;");

        // Tlačítka pro změnu velikosti (vlevo)
        size100 = createSizeButton("100%", 1.0);
        size75 = createSizeButton("75%", 0.75);
        size50 = createSizeButton("50%", 0.5);

        HBox sizeBox = new HBox(10, size100, size75, size50);
        sizeBox.setAlignment(Pos.CENTER_LEFT);

        // Label s aktuální úrovní (uprostřed)
        levelLabel = new Label();
        levelLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        updateLevelLabel();

        // Tlačítka pro navigaci (vpravo)
        prevLevel = createNavButton("← Předchozí", "prev");
        reset = createNavButton("Reset", "reset");
        nextLevel = createNavButton("Další →", "next");

        HBox navBox = new HBox(10, prevLevel, reset, nextLevel);
        navBox.setAlignment(Pos.CENTER_RIGHT);

        // Rozložení pomocí Regionů pro zarovnání
        setSpacing(20);
        getChildren().addAll(sizeBox, levelLabel, navBox);

        // Nastavení růstu komponent pro správné zarovnání
        HBox.setHgrow(sizeBox, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(navBox, javafx.scene.layout.Priority.ALWAYS);

        sizeBox.setMaxWidth(Double.MAX_VALUE);
        navBox.setMaxWidth(Double.MAX_VALUE);
    }

    /**
     * Vytvoří tlačítko pro změnu velikosti.
     *
     * @param text Text tlačítka
     * @param scale Měřítko velikosti
     * @return Vytvořené tlačítko
     */
    private Button createSizeButton(String text, double scale) {
        Button button = new Button(text);
        button.setStyle("-fx-font-size: 12px; -fx-padding: 5 10;");
        button.setOnAction(e -> resize(scale));
        return button;
    }

    /**
     * Vytvoří tlačítko pro navigaci.
     *
     * @param text Text tlačítka
     * @param action Akce tlačítka
     * @return Vytvořené tlačítko
     */
    private Button createNavButton(String text, String action) {
        Button button = new Button(text);
        button.setStyle("-fx-font-size: 12px; -fx-padding: 5 10;");

        switch (action) {
            case "prev":
                button.setOnAction(e -> game.previousLevel());
                break;
            case "reset":
                button.setOnAction(e -> game.resetLevel());
                break;
            case "next":
                button.setOnAction(e -> game.nextLevel());
                break;
        }

        return button;
    }

    /**
     * Změní velikost okna aplikace.
     *
     * @param scale Měřítko velikosti (1.0 = 100%, 0.75 = 75%, 0.5 = 50%)
     */
    private void resize(double scale) {
        game.resizeStage(scale);
    }

    /**
     * Aktualizuje text labelu s aktuální úrovní.
     */
    public void updateLevelLabel() {
        levelLabel.setText("Level " + (game.getCurrentLevelIndex() + 1) + "/" + game.getTotalLevels());
    }
}
