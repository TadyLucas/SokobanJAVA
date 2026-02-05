package com.example.sokoban2test;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * ImageManager — manages all game images and scales them according to a fixed tile size.
 * Only one mode: tiles are always square and exactly tileSize pixels.
 */
public class ImageManager {
    private static ImageManager instance;

    private final Map<String, Image> originalImages = new HashMap<>();
    private final Map<String, Image> scaledImages = new HashMap<>();

    private int tileSize = 80; // default tile size

    private ImageManager() {
        loadOriginalImages();
        scaleAllImagesToTileSize();
    }

    public static synchronized ImageManager getInstance() {
        if (instance == null) instance = new ImageManager();
        return instance;
    }

    /* -------------------- Loading originals -------------------- */

    private void loadOriginalImages() {
        System.out.println("Načítám originální obrázky...");

        try {
            loadOriginalImage("wall", "/assets/Wall.png");
            loadOriginalImage("box", "/assets/Box.png");
            loadOriginalImage("box_on_target", "/assets/Box_placed.png");
            loadOriginalImage("playerA", "/assets/SpriteA.png");
            loadOriginalImage("playerD", "/assets/SpriteD.png");
            loadOriginalImage("playerW", "/assets/SpriteW.png");
            loadOriginalImage("playerS", "/assets/SpriteS.png");
            loadOriginalImage("target", "/assets/Target.png");

            originalImages.put("floor", null);
            createPlayerOnTargetImage();
        } catch (Exception e) {
            System.err.println("Chyba při načítání obrázků: " + e.getMessage());
            createFallbackImages();
        }
    }

    private void loadOriginalImage(String key, String path) throws Exception {
        InputStream is = getClass().getResourceAsStream(path);
        if (is == null) throw new Exception("Obrázek nebyl nalezen: " + path);

        Image image = new Image(is);
        if (image.isError()) throw new Exception("Chyba při načítání obrázku: " + path);

        originalImages.put(key, image);
        System.out.println("✓ Načten originál: " + path + " (" + (int)image.getWidth() + "x" + (int)image.getHeight() + ")");
    }

    private void createPlayerOnTargetImage() {
        Image player = originalImages.get("player");
        if (player == null) return;

        Canvas canvas = new Canvas(player.getWidth(), player.getHeight());
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, player.getWidth(), player.getHeight());
        gc.drawImage(player, 0, 0);

        gc.setStroke(Color.LIMEGREEN);
        gc.setLineWidth(3);
        gc.strokeOval(2, 2, player.getWidth() - 4, player.getHeight() - 4);

        originalImages.put("player_on_target", canvas.snapshot(null, null));
    }

    /* -------------------- Scaling -------------------- */

    /**
     * Set the absolute tile size in pixels. All images are rescaled.
     */
    public void setTileSize(int size) {
        if (size <= 0) return;
        // optional clamp to reasonable min
        this.tileSize = Math.max(1, size);
        scaleAllImagesToTileSize();
        System.out.println("ImageManager: tileSize set to " + this.tileSize + "px");
    }

    public int getTileSize() {
        return tileSize;
    }

    private void scaleAllImagesToTileSize() {
        scaledImages.clear();
        for (Map.Entry<String, Image> entry : originalImages.entrySet()) {
            String key = entry.getKey();
            Image original = entry.getValue();
            if (original == null) {
                scaledImages.put(key, null);
            } else {
                scaledImages.put(key, scaleImage(original, tileSize, tileSize));
            }
        }
    }

    private Image scaleImage(Image original, int width, int height) {
        WritableImage scaled = new WritableImage(Math.max(1, width), Math.max(1, height));
        PixelReader reader = original.getPixelReader();
        PixelWriter writer = scaled.getPixelWriter();

        double scaleX = original.getWidth() / (double) width;
        double scaleY = original.getHeight() / (double) height;

        for (int y = 0; y < height; y++) {
            int srcY = Math.min((int)(y * scaleY), (int)original.getHeight() - 1);
            for (int x = 0; x < width; x++) {
                int srcX = Math.min((int)(x * scaleX), (int)original.getWidth() - 1);
                writer.setColor(x, y, reader.getColor(srcX, srcY));
            }
        }
        return scaled;
    }

    /* -------------------- Fallback -------------------- */

    private void createFallbackImages() {
        originalImages.put("wall", createColoredTile(Color.SADDLEBROWN, "W", false));
        originalImages.put("box", createColoredTile(Color.ORANGE, "B", true));
        originalImages.put("box_on_target", createColoredTile(Color.GREEN, "X", true));
        originalImages.put("player", createColoredTile(Color.BLUE, "P", true));
        originalImages.put("player_on_target", createColoredTile(Color.DARKBLUE, "Q", true));
        originalImages.put("target", createTargetTile());
        originalImages.put("floor", null);
        // after fallback, ensure scaled images exist
        scaleAllImagesToTileSize();
    }

    private Image createColoredTile(Color color, String text, boolean rounded) {
        Canvas canvas = new Canvas(tileSize, tileSize);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.clearRect(0, 0, tileSize, tileSize);

        if (rounded) {
            gc.setFill(color);
            gc.fillRoundRect(5, 5, tileSize - 10, tileSize - 10, 10, 10);
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(2);
            gc.strokeRoundRect(5, 5, tileSize - 10, tileSize - 10, 10, 10);
        } else {
            gc.setFill(color);
            gc.fillRect(0, 0, tileSize, tileSize);
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(2);
            gc.strokeRect(1, 1, tileSize - 2, tileSize - 2);
        }

        if (!text.isEmpty()) {
            gc.setFill(Color.WHITE);
            gc.setFont(javafx.scene.text.Font.font(Math.max(8, tileSize / 3)));
            gc.fillText(text, tileSize/4.0, tileSize/2.0);
        }

        return canvas.snapshot(null, null);
    }

    private Image createTargetTile() {
        Canvas canvas = new Canvas(tileSize, tileSize);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, tileSize, tileSize);

        gc.setStroke(Color.LIMEGREEN);
        gc.setLineWidth(3);
        gc.strokeOval(10, 10, tileSize - 20, tileSize - 20);
        gc.setLineWidth(2);
        gc.strokeOval(15, 15, tileSize - 30, tileSize - 30);
        gc.strokeLine(tileSize / 2.0, 15, tileSize / 2.0, tileSize - 15);
        gc.strokeLine(15, tileSize / 2.0, tileSize - 15, tileSize / 2.0);

        return canvas.snapshot(null, null);
    }

    /* -------------------- Accessors -------------------- */

    public Image getImage(String key) {
        return scaledImages.get(key);
    }

    public Image getImageForTile(char tileType) {
        switch (tileType) {
            case 'W': return getImage("wall");
            case 'B': return getImage("box");
            case 'X': return getImage("box_on_target");
            case 'P': return getImage("player");
            case 'Q': return getImage("player_on_target");
            case 'T': return getImage("target");
            case '.': return null; // floor
            default: return null;
        }
    }
}
