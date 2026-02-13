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
 * ImageManager — spravuje všechny obrázky hry a škáluje je podle pevně
 * definované velikosti dlaždice (tileSize).
 * Obrázky jsou vždy čtvercové o rozměru tileSize × tileSize.
 */
public class ImageManager {
    private static ImageManager instance;

    // Mapování klíče → originální obrázek (v původním rozlišení)
    private final Map<String, Image> originalImages = new HashMap<>();

    // Mapování klíče → škálovaný obrázek (podle aktuálního tileSize)
    private final Map<String, Image> scaledImages = new HashMap<>();

    // Výchozí velikost jedné dlaždice (v pixelech)
    private int tileSize = 80;

    /**
     * Soukromý konstruktor (Singleton pattern).
     * Načte originální obrázky a ihned je přepočítá na aktuální tileSize.
     */
    private ImageManager() {
        loadOriginalImages();
        scaleAllImagesToTileSize();
    }

    /**
     * Vrátí jedinou instanci ImageManageru.
     * Pokud ještě neexistuje, vytvoří ji.
     */
    public static synchronized ImageManager getInstance() {
        if (instance == null) instance = new ImageManager();
        return instance;
    }

    /* -------------------- Loading originals -------------------- */

    /**
     * Načte všechny originální obrázky ze složky /assets
     * a uloží je do mapy originalImages.
     */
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

            // Podlaha nemá obrázek (vykresluje se prázdné pole)
            originalImages.put("floor", null);

            // Vytvoří speciální obrázek hráče na cíli
            createPlayerOnTargetImage();
        } catch (Exception e) {
            System.err.println("Chyba při načítání obrázků: " + e.getMessage());
        }
    }

    /**
     * Načte jeden obrázek z resource cesty a uloží jej do mapy originalImages.
     *
     * @param key  klíč pod kterým bude obrázek uložen
     * @param path cesta k obrázku ve složce resources
     * @throws Exception pokud obrázek nelze najít nebo načíst
     */
    private void loadOriginalImage(String key, String path) throws Exception {
        InputStream is = getClass().getResourceAsStream(path);
        if (is == null) throw new Exception("Obrázek nebyl nalezen: " + path);

        Image image = new Image(is);
        if (image.isError()) throw new Exception("Chyba při načítání obrázku: " + path);

        originalImages.put(key, image);
        System.out.println("✓ Načten originál: " + path + " (" + (int)image.getWidth() + "x" + (int)image.getHeight() + ")");
    }

    /**
     * Vytvoří speciální obrázek hráče stojícího na cíli.
     * Použije originální obrázek hráče a dokreslí kolem něj zelený kruh.
     */
    private void createPlayerOnTargetImage() {
        Image player = originalImages.get("player");
        if (player == null) return;

        Canvas canvas = new Canvas(player.getWidth(), player.getHeight());
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Vyčistí plátno a vykreslí hráče
        gc.clearRect(0, 0, player.getWidth(), player.getHeight());
        gc.drawImage(player, 0, 0);

        // Vykreslí zelený obrys kolem hráče
        gc.setStroke(Color.LIMEGREEN);
        gc.setLineWidth(3);
        gc.strokeOval(2, 2, player.getWidth() - 4, player.getHeight() - 4);

        // Uloží nový obrázek do mapy
        originalImages.put("player_on_target", canvas.snapshot(null, null));
    }

    /* -------------------- Scaling -------------------- */

    /**
     * Nastaví novou velikost dlaždice v pixelech.
     * Po změně automaticky přepočítá všechny obrázky.
     *
     * @param size nová velikost dlaždice (musí být > 0)
     */
    public void setTileSize(int size) {
        if (size <= 0) return;

        this.tileSize = size;
        scaleAllImagesToTileSize();

        System.out.println("ImageManager: tileSize set to " + this.tileSize + "px");
    }

    /**
     * Vrátí aktuální velikost dlaždice.
     */
    public int getTileSize() {
        return tileSize;
    }

    /**
     * Přepočítá všechny originální obrázky na aktuální tileSize
     * a uloží je do mapy scaledImages.
     */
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

    /**
     * Manuálně škáluje obrázek na zadanou šířku a výšku.
     * Používá jednoduchý nearest-neighbor přepočet pixelů.
     *
     * @param original původní obrázek
     * @param width    cílová šířka
     * @param height   cílová výška
     * @return nový škálovaný obrázek
     */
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

    /* -------------------- Accessors -------------------- */

    /**
     * Vrátí škálovaný obrázek podle klíče.
     *
     * @param key název obrázku
     * @return škálovaný Image nebo null
     */
    public Image getImage(String key) {
        return scaledImages.get(key);
    }

    /**
     * Vrátí obrázek podle typu dlaždice v herní mapě.
     *
     * W = wall
     * B = box
     * X = box on target
     * P = player
     * Q = player on target
     * T = target
     * . = floor
     *
     * @param tileType znak reprezentující typ pole
     * @return odpovídající obrázek nebo null
     */
    public Image getImageForTile(char tileType) {
        switch (tileType) {
            case 'W': return getImage("wall");
            case 'B': return getImage("box");
            case 'X': return getImage("box_on_target");
            case 'P': return getImage("player");
            case 'Q': return getImage("player_on_target");
            case 'T': return getImage("target");
            case '.': return null; // podlaha
            default: return null;
        }
    }
}
