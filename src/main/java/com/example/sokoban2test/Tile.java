package com.example.sokoban2test;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/**
 * Třída reprezentující jednu dlaždici herní plochy s obrázkem.
 */
public class Tile extends StackPane {
    private ImageView imageView;
    private char tileType;

    /**
     * Konstruktor dlaždice.
     */
    public Tile(char tileType) {
        this.tileType = tileType;

        // Získej obrázek pro tento typ dlaždice
        ImageManager imageManager = ImageManager.getInstance();
        Image image = imageManager.getImageForTile(tileType);

        if (image != null) {
            // Pokud máme obrázek, vytvoříme ImageView
            this.imageView = new ImageView(image);
            imageView.setFitWidth(imageManager.getTileSize());
            imageView.setFitHeight(imageManager.getTileSize());
            imageView.setSmooth(true);

            // Pro hráče zachováme poměr stran
            if (tileType == 'P' || tileType == 'Q') {
                imageView.setPreserveRatio(true);
            }

            // Přidání obrázku do dlaždice
            getChildren().add(imageView);
        } else {
            // Pro floor (tileType == '.') nepřidáváme žádný obrázek
            // Použije se barva pozadí herní plochy
            this.imageView = null;

            // Vytvoř prázdný StackPane s průhledným pozadím
            this.setStyle("-fx-background-color: transparent;");
        }

        // Vypnout focusovatelnost
        setFocusTraversable(false);
    }

    /**
     * Aktualizuje obrázek dlaždice.
     */
    public void updateTile(char newTileType, Direction playerDirection) {
        if (this.tileType != newTileType || newTileType == 'P' || newTileType == 'Q') {
            this.tileType = newTileType;

            ImageManager imageManager = ImageManager.getInstance();
            Image image = null;

            // 🎮 PLAYER SPRITES (direction-based)
            if (newTileType == 'P' || newTileType == 'Q') {
                image = switch (playerDirection) {
                    case UP -> imageManager.getImage("playerW");
                    case DOWN -> imageManager.getImage("playerS");
                    case LEFT -> imageManager.getImage("playerA");
                    case RIGHT -> imageManager.getImage("playerD");
                };
            } else {
                // 🧱 OTHER TILES
                image = imageManager.getImageForTile(newTileType);
            }

            if (image != null) {
                if (imageView == null) {
                    imageView = new ImageView(image);
                    imageView.setFitWidth(imageManager.getTileSize());
                    imageView.setFitHeight(imageManager.getTileSize());
                    imageView.setSmooth(true);
                    getChildren().add(imageView);
                } else {
                    imageView.setImage(image);
                }

                imageView.setPreserveRatio(true);
            } else {
                if (imageView != null) {
                    getChildren().remove(imageView);
                    imageView = null;
                }
                setStyle("-fx-background-color: transparent;");
            }
        }
    }


    /**
     * Získá typ pole.
     */
    public char getTileType() {
        return tileType;
    }

}